import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import { Type } from 'class-transformer';
import { ArrayMinSize, IsArray, IsEnum, IsInt, IsOptional, IsString, MaxLength, Min, ValidateNested } from 'class-validator';
import { StatutCommande } from '../commande.entity';

export class LigneRequest {
  @ApiProperty({ example: 1 })
  @IsInt({ message: 'produitId doit etre un entier' }) @Min(1)
  produitId!: number;

  @ApiProperty({ example: 2 })
  @IsInt({ message: 'quantite doit etre un entier' }) @Min(1, { message: 'quantite minimale : 1' })
  quantite!: number;
}

export class CommandeRequest {
  @ApiPropertyOptional({ description: 'Membre concerne (coach/admin seulement ; un membre commande pour lui-meme, lu dans le JWT)', example: 'amine' })
  @IsOptional() @IsString() @MaxLength(100)
  membreId?: string;

  @ApiProperty({ type: [LigneRequest] })
  @IsArray() @ArrayMinSize(1, { message: 'la commande doit contenir au moins un produit' })
  @ValidateNested({ each: true }) @Type(() => LigneRequest)
  lignes!: LigneRequest[];
}

export class StatutRequest {
  @ApiProperty({ enum: StatutCommande, example: StatutCommande.VALIDEE })
  @IsEnum(StatutCommande, { message: 'statut : EN_ATTENTE, VALIDEE ou ANNULEE' })
  statut!: StatutCommande;
}

export class LigneResponse {
  @ApiPropertyOptional() produitId?: number | null;
  @ApiProperty() produitNom!: string;
  @ApiProperty() quantite!: number;
  @ApiProperty() prixUnitaire!: number;
  @ApiProperty() sousTotal!: number;
}

export class CommandeResponse {
  @ApiProperty() id!: number;
  @ApiProperty() membreId!: string;
  @ApiProperty() date!: Date;
  @ApiProperty() montantTotal!: number;
  @ApiProperty({ enum: StatutCommande }) statut!: StatutCommande;
  @ApiProperty() nombreArticles!: number;
  @ApiProperty({ description: 'Resume lisible des lignes' }) articles!: string;
  @ApiProperty({ type: [LigneResponse] }) lignes!: LigneResponse[];
}
