import { Injectable, Logger } from '@nestjs/common';
import * as nodemailer from 'nodemailer';
import { appConfig } from '../config/config-server';
import { Produit } from '../produits/produit.entity';

/**
 * Alerte "stock faible" : prevenir l'administrateur quand un produit passe sous le seuil.
 * - Toujours : message dans la console (comme les notifications RabbitMQ des autres services).
 * - Si un serveur SMTP est configure (boutique.smtp.host) : e-mail envoye a l'administrateur.
 */
@Injectable()
export class AlerteStockService {
  private readonly log = new Logger('AlerteStock');

  async verifier(produits: Produit[]): Promise<void> {
    const seuil = appConfig.getNumber('boutique.stock.seuil-alerte');
    const faibles = produits.filter((p) => p.quantiteStock <= seuil);
    for (const p of faibles) {
      console.log('===========================');
      console.log('   ALERTE STOCK FAIBLE     ');
      console.log('===========================');
      console.log(`Produit "${p.nom}" : plus que ${p.quantiteStock} en stock (seuil ${seuil}). Pensez a reapprovisionner.`);
      console.log('===========================');
      await this.envoyerEmail(p, seuil);
    }
  }

  private async envoyerEmail(p: Produit, seuil: number): Promise<void> {
    const host = appConfig.get('boutique.smtp.host');
    const destinataire = appConfig.get('boutique.alerte.email-admin');
    if (!host) {
      this.log.log(`SMTP non configure : e-mail non envoye a ${destinataire} (alerte affichee dans la console)`);
      return;
    }
    try {
      const transport = nodemailer.createTransport({
        host,
        port: appConfig.getNumber('boutique.smtp.port') || 587,
        auth: appConfig.get('boutique.smtp.username')
          ? { user: appConfig.get('boutique.smtp.username'), pass: appConfig.get('boutique.smtp.password') }
          : undefined,
      });
      await transport.sendMail({
        from: appConfig.get('boutique.smtp.from') || 'boutique@gymflow.tn',
        to: destinataire,
        subject: `[GymFlow] Stock faible : ${p.nom}`,
        text: `Le produit "${p.nom}" n'a plus que ${p.quantiteStock} unite(s) en stock (seuil : ${seuil}).`,
      });
      this.log.log(`E-mail d'alerte envoye a ${destinataire} pour "${p.nom}"`);
    } catch (e: any) {
      this.log.error(`Echec d'envoi de l'e-mail d'alerte : ${e.message}`);
    }
  }
}
