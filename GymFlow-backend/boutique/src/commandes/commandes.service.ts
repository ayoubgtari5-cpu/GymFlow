import { ConflictException, ForbiddenException, Injectable, NotFoundException } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { DataSource, EntityManager, In, Repository } from 'typeorm';
import { Produit } from '../produits/produit.entity';
import { AlerteStockService } from '../alertes/alerte-stock.service';
import { Utilisateur } from '../security/roles.decorator';
import { Commande, LigneCommande, StatutCommande } from './commande.entity';
import { CommandeRequest, CommandeResponse, LigneRequest } from './dto/commande.dto';

@Injectable()
export class CommandesService {
  constructor(
    @InjectRepository(Commande) private readonly repo: Repository<Commande>,
    private readonly dataSource: DataSource,
    private readonly alertes: AlerteStockService,
  ) {}

  /** Un membre ne voit que ses commandes ; coach et admin voient tout (filtre membreId optionnel). */
  async lister(user: Utilisateur, membreId?: string, statut?: StatutCommande): Promise<CommandeResponse[]> {
    const where: any = {};
    if (this.estMembreSeulement(user)) where.membreId = user.username;
    else if (membreId) where.membreId = membreId;
    if (statut) where.statut = statut;
    const commandes = await this.repo.find({ where, order: { date: 'DESC' } });
    return commandes.map((c) => this.toResponse(c));
  }

  async lire(id: number, user: Utilisateur): Promise<CommandeResponse> {
    const c = await this.get(id);
    this.verifierAcces(c, user);
    return this.toResponse(c);
  }

  /**
   * Passer une commande : verification du stock, decrement du stock et enregistrement
   * de la commande dans UNE SEULE transaction (tout ou rien).
   * 409 si un produit n'a pas assez de stock : rien n'est enregistre.
   */
  async creer(req: CommandeRequest, user: Utilisateur): Promise<CommandeResponse> {
    const membreId = this.estMembreSeulement(user) || !req.membreId ? user.username : req.membreId;
    const lignes = this.regrouper(req.lignes);
    const touches: Produit[] = [];

    const saved = await this.dataSource.transaction(async (em) => {
      const produits = await this.verrouiller(em, lignes.map((l) => l.produitId));
      const commande = em.create(Commande, { membreId, statut: StatutCommande.EN_ATTENTE, lignes: [], montantTotal: 0 });
      for (const l of lignes) {
        const p = produits.get(l.produitId);
        if (!p) throw new NotFoundException(`Produit ${l.produitId} introuvable`);
        if (p.quantiteStock < l.quantite) {
          throw new ConflictException(`Stock insuffisant pour "${p.nom}" : ${p.quantiteStock} disponible(s), ${l.quantite} demande(s)`);
        }
        p.quantiteStock -= l.quantite;
        touches.push(p);
        commande.lignes.push(em.create(LigneCommande, {
          produit: p, produitId: p.id, produitNom: p.nom, quantite: l.quantite, prixUnitaire: p.prix,
        }));
      }
      commande.montantTotal = this.total(commande.lignes);
      await em.save(Produit, touches);
      return em.save(Commande, commande);
    });

    await this.alertes.verifier(touches); // apres le commit
    return this.toResponse(saved);
  }

  /** Modifier les produits d'une commande EN_ATTENTE : l'ancien stock est rendu, le nouveau est pris (transaction). */
  async modifier(id: number, req: CommandeRequest, user: Utilisateur): Promise<CommandeResponse> {
    const lignes = this.regrouper(req.lignes);
    const touches: Produit[] = [];
    const saved = await this.dataSource.transaction(async (em) => {
      const c = await em.findOne(Commande, { where: { id } });
      if (!c) throw new NotFoundException(`Commande ${id} introuvable`);
      this.verifierAcces(c, user);
      if (c.statut !== StatutCommande.EN_ATTENTE) {
        throw new ConflictException(`Commande ${id} ${c.statut} : seule une commande EN_ATTENTE peut etre modifiee`);
      }
      const ids = [...new Set([...c.lignes.map((l) => l.produitId!).filter(Boolean), ...lignes.map((l) => l.produitId)])];
      const produits = await this.verrouiller(em, ids);
      c.lignes.forEach((l) => { const p = l.produitId ? produits.get(l.produitId) : undefined; if (p) p.quantiteStock += l.quantite; });
      await em.delete(LigneCommande, { commande: { id } });
      c.lignes = [];
      for (const l of lignes) {
        const p = produits.get(l.produitId);
        if (!p) throw new NotFoundException(`Produit ${l.produitId} introuvable`);
        if (p.quantiteStock < l.quantite) {
          throw new ConflictException(`Stock insuffisant pour "${p.nom}" : ${p.quantiteStock} disponible(s), ${l.quantite} demande(s)`);
        }
        p.quantiteStock -= l.quantite;
        c.lignes.push(em.create(LigneCommande, { produit: p, produitId: p.id, produitNom: p.nom, quantite: l.quantite, prixUnitaire: p.prix }));
      }
      if (req.membreId && !this.estMembreSeulement(user)) c.membreId = req.membreId;
      c.montantTotal = this.total(c.lignes);
      touches.push(...produits.values());
      await em.save(Produit, touches);
      return em.save(Commande, c);
    });
    await this.alertes.verifier(touches);
    return this.toResponse(saved);
  }

  /** EN_ATTENTE -> VALIDEE ; EN_ATTENTE ou VALIDEE -> ANNULEE (stock rendu). Sinon 409. */
  async changerStatut(id: number, statut: StatutCommande): Promise<CommandeResponse> {
    const saved = await this.dataSource.transaction(async (em) => {
      const c = await em.findOne(Commande, { where: { id } });
      if (!c) throw new NotFoundException(`Commande ${id} introuvable`);
      const permis: Record<StatutCommande, StatutCommande[]> = {
        [StatutCommande.EN_ATTENTE]: [StatutCommande.VALIDEE, StatutCommande.ANNULEE],
        [StatutCommande.VALIDEE]: [StatutCommande.ANNULEE],
        [StatutCommande.ANNULEE]: [],
      };
      if (!permis[c.statut].includes(statut)) {
        throw new ConflictException(`Transition impossible : ${c.statut} -> ${statut}`);
      }
      if (statut === StatutCommande.ANNULEE) await this.rendreStock(em, c);
      c.statut = statut;
      return em.save(Commande, c);
    });
    return this.toResponse(saved);
  }

  /** Suppression administrative : le stock est rendu si la commande n'etait pas annulee. */
  async supprimer(id: number): Promise<void> {
    await this.dataSource.transaction(async (em) => {
      const c = await em.findOne(Commande, { where: { id } });
      if (!c) throw new NotFoundException(`Commande ${id} introuvable`);
      if (c.statut !== StatutCommande.ANNULEE) await this.rendreStock(em, c);
      await em.remove(Commande, c);
    });
  }

  // ------------------------------------------------------------------ utilitaires
  private async get(id: number): Promise<Commande> {
    const c = await this.repo.findOne({ where: { id } });
    if (!c) throw new NotFoundException(`Commande ${id} introuvable`);
    return c;
  }

  /** Verrou en ecriture sur les produits (SELECT ... FOR UPDATE) : deux commandes simultanees ne vendent pas le meme stock. */
  private async verrouiller(em: EntityManager, ids: number[]): Promise<Map<number, Produit>> {
    if (ids.length === 0) return new Map();
    const produits = await em.getRepository(Produit).createQueryBuilder('p')
      .setLock('pessimistic_write').where({ id: In(ids) }).getMany();
    return new Map(produits.map((p) => [p.id, p]));
  }

  private async rendreStock(em: EntityManager, c: Commande): Promise<void> {
    const produits = await this.verrouiller(em, c.lignes.map((l) => l.produitId!).filter(Boolean));
    c.lignes.forEach((l) => { const p = l.produitId ? produits.get(l.produitId) : undefined; if (p) p.quantiteStock += l.quantite; });
    await em.save(Produit, [...produits.values()]);
  }

  /** Le meme produit present deux fois devient une seule ligne */
  private regrouper(lignes: LigneRequest[]): LigneRequest[] {
    const m = new Map<number, number>();
    lignes.forEach((l) => m.set(l.produitId, (m.get(l.produitId) ?? 0) + l.quantite));
    return [...m.entries()].map(([produitId, quantite]) => ({ produitId, quantite }));
  }

  private total(lignes: LigneCommande[]): number {
    return Math.round(lignes.reduce((s, l) => s + Number(l.prixUnitaire) * l.quantite, 0) * 100) / 100;
  }

  private estMembreSeulement(user: Utilisateur): boolean {
    return !user.roles.includes('admin') && !user.roles.includes('coach');
  }

  private verifierAcces(c: Commande, user: Utilisateur): void {
    if (this.estMembreSeulement(user) && c.membreId !== user.username) {
      throw new ForbiddenException('Cette commande appartient a un autre membre');
    }
  }

  toResponse(c: Commande): CommandeResponse {
    const lignes = (c.lignes ?? []).map((l) => ({
      produitId: l.produitId, produitNom: l.produitNom, quantite: l.quantite,
      prixUnitaire: Number(l.prixUnitaire), sousTotal: Math.round(Number(l.prixUnitaire) * l.quantite * 100) / 100,
    }));
    return {
      id: c.id, membreId: c.membreId, date: c.date, montantTotal: Number(c.montantTotal), statut: c.statut,
      nombreArticles: lignes.reduce((s, l) => s + l.quantite, 0),
      articles: lignes.map((l) => `${l.quantite} x ${l.produitNom}`).join(', '),
      lignes,
    };
  }
}
