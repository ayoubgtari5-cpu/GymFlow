import { Body, Controller, Delete, Get, HttpCode, Param, ParseIntPipe, Post, Put, Query } from '@nestjs/common';
import { ApiBearerAuth, ApiOperation, ApiQuery, ApiResponse, ApiTags } from '@nestjs/swagger';
import { Roles } from '../security/roles.decorator';
import { ProduitsService } from './produits.service';
import { ProduitRequest, ProduitResponse } from './dto/produit.dto';

@ApiTags('Produits')
@ApiBearerAuth()
@Controller('api/produits')
export class ProduitsController {
  constructor(private readonly service: ProduitsService) {}

  @Get()
  @Roles('membre', 'coach', 'admin')
  @ApiOperation({ summary: 'Lister et filtrer les produits', description: 'Appele par Nutrition (OpenFeign) avec categorie=complement.' })
  @ApiQuery({ name: 'categorie', required: false, example: 'complement' })
  lister(@Query('categorie') categorie?: string): Promise<ProduitResponse[]> {
    return this.service.lister(categorie);
  }

  @Get(':id')
  @Roles('membre', 'coach', 'admin')
  @ApiOperation({ summary: 'Obtenir un produit' })
  @ApiResponse({ status: 404, description: 'Produit introuvable' })
  lire(@Param('id', ParseIntPipe) id: number): Promise<ProduitResponse> {
    return this.service.lire(id);
  }

  @Post()
  @Roles('admin')
  @ApiOperation({ summary: 'Ajouter un produit' })
  @ApiResponse({ status: 201, description: 'Produit ajoute' })
  @ApiResponse({ status: 400, description: 'Donnees invalides' })
  @ApiResponse({ status: 409, description: 'Nom deja utilise' })
  creer(@Body() req: ProduitRequest): Promise<ProduitResponse> {
    return this.service.creer(req);
  }

  @Put(':id')
  @Roles('admin')
  @ApiOperation({ summary: 'Modifier un produit (prix, stock...)' })
  @ApiResponse({ status: 404, description: 'Produit introuvable' })
  modifier(@Param('id', ParseIntPipe) id: number, @Body() req: ProduitRequest): Promise<ProduitResponse> {
    return this.service.modifier(id, req);
  }

  @Delete(':id')
  @Roles('admin')
  @HttpCode(204)
  @ApiOperation({ summary: 'Supprimer un produit' })
  @ApiResponse({ status: 204, description: 'Produit supprime' })
  @ApiResponse({ status: 404, description: 'Produit introuvable' })
  supprimer(@Param('id', ParseIntPipe) id: number): Promise<void> {
    return this.service.supprimer(id);
  }
}
