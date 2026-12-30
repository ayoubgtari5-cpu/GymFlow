import { Body, Controller, Delete, Get, HttpCode, Param, ParseIntPipe, Patch, Post, Put, Query } from '@nestjs/common';
import { ApiBearerAuth, ApiOperation, ApiQuery, ApiResponse, ApiTags } from '@nestjs/swagger';
import { Roles, Utilisateur } from '../security/roles.decorator';
import { CurrentUser } from '../security/current-user.decorator';
import { CommandesService } from './commandes.service';
import { StatutCommande } from './commande.entity';
import { CommandeRequest, CommandeResponse, StatutRequest } from './dto/commande.dto';

@ApiTags('Commandes')
@ApiBearerAuth()
@Controller('api/commandes')
export class CommandesController {
  constructor(private readonly service: CommandesService) {}

  @Get()
  @Roles('membre', 'coach', 'admin')
  @ApiOperation({ summary: 'Lister les commandes', description: 'Un membre ne voit que ses propres commandes.' })
  @ApiQuery({ name: 'membreId', required: false })
  @ApiQuery({ name: 'statut', required: false, enum: StatutCommande })
  lister(@CurrentUser() user: Utilisateur, @Query('membreId') membreId?: string,
         @Query('statut') statut?: StatutCommande): Promise<CommandeResponse[]> {
    return this.service.lister(user, membreId, statut);
  }

  @Get(':id')
  @Roles('membre', 'coach', 'admin')
  @ApiOperation({ summary: 'Obtenir une commande' })
  @ApiResponse({ status: 404, description: 'Commande introuvable' })
  lire(@Param('id', ParseIntPipe) id: number, @CurrentUser() user: Utilisateur): Promise<CommandeResponse> {
    return this.service.lire(id, user);
  }

  @Post()
  @Roles('membre', 'coach', 'admin')
  @ApiOperation({ summary: 'Passer une commande', description: 'Commande et decrement du stock dans une meme transaction.' })
  @ApiResponse({ status: 201, description: 'Commande enregistree (EN_ATTENTE)' })
  @ApiResponse({ status: 400, description: 'Donnees invalides' })
  @ApiResponse({ status: 404, description: 'Produit introuvable' })
  @ApiResponse({ status: 409, description: 'Stock insuffisant' })
  creer(@Body() req: CommandeRequest, @CurrentUser() user: Utilisateur): Promise<CommandeResponse> {
    return this.service.creer(req, user);
  }

  @Put(':id')
  @Roles('admin')
  @ApiOperation({ summary: 'Modifier les produits d une commande EN_ATTENTE' })
  @ApiResponse({ status: 409, description: 'Commande deja validee/annulee ou stock insuffisant' })
  modifier(@Param('id', ParseIntPipe) id: number, @Body() req: CommandeRequest,
           @CurrentUser() user: Utilisateur): Promise<CommandeResponse> {
    return this.service.modifier(id, req, user);
  }

  @Patch(':id/statut')
  @Roles('admin')
  @ApiOperation({ summary: 'Valider ou annuler', description: 'ANNULEE rend le stock. Transition interdite -> 409.' })
  @ApiResponse({ status: 404, description: 'Commande introuvable' })
  @ApiResponse({ status: 409, description: 'Transition impossible' })
  changerStatut(@Param('id', ParseIntPipe) id: number, @Body() req: StatutRequest): Promise<CommandeResponse> {
    return this.service.changerStatut(id, req.statut);
  }

  @Delete(':id')
  @Roles('admin')
  @HttpCode(204)
  @ApiOperation({ summary: 'Supprimer une commande', description: 'Le stock est rendu si la commande n etait pas annulee.' })
  @ApiResponse({ status: 404, description: 'Commande introuvable' })
  supprimer(@Param('id', ParseIntPipe) id: number): Promise<void> {
    return this.service.supprimer(id);
  }
}
