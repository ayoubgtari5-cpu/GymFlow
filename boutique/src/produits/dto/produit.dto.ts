import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import { IsInt, IsNotEmpty, IsNumber, IsOptional, IsString, MaxLength, Min } from 'class-validator';

export class ProduitRequest {
  @ApiProperty({ example: 'Whey proteine 1 kg' })
  @IsString() @IsNotEmpty({ message: 'nom est obligatoire' }) @MaxLength(100)
  nom!: string;

  @ApiProperty({ example: 'complement', description: 'complement, accessoire, vetement, boisson...' })
  @IsString() @IsNotEmpty({ message: 'categorie est obligatoire' }) @MaxLength(50)
  categorie!: string;

  @ApiPropertyOptional({ example: 'Proteine en poudre, gout vanille' })
  @IsOptional() @IsString() @MaxLength(500)
  description?: string;

  @ApiProperty({ example: 89.9 })
  @IsNumber({ maxDecimalPlaces: 2 }, { message: 'prix doit etre un nombre' }) @Min(0, { message: 'prix doit etre positif' })
  prix!: number;

  @ApiProperty({ example: 20 })
  @IsInt({ message: 'quantiteStock doit etre un entier' }) @Min(0, { message: 'quantiteStock doit etre positif' })
  quantiteStock!: number;

  @ApiPropertyOptional({ example: 'https://exemple.com/whey.jpg' })
  @IsOptional() @IsString() @MaxLength(500)
  photoUrl?: string;
}

export class ProduitResponse {
  @ApiProperty() id!: number;
  @ApiProperty() nom!: string;
  @ApiProperty() categorie!: string;
  @ApiPropertyOptional() description?: string;
  @ApiProperty() prix!: number;
  @ApiProperty() quantiteStock!: number;
  @ApiPropertyOptional() photoUrl?: string;
  @ApiProperty({ description: 'true si le stock est sous le seuil d alerte' }) stockFaible!: boolean;
}
