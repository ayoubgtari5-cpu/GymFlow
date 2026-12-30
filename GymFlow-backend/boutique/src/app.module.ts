import { Module } from '@nestjs/common';
import { APP_FILTER, APP_GUARD } from '@nestjs/core';
import { TypeOrmModule } from '@nestjs/typeorm';
import { PassportModule } from '@nestjs/passport';
import { appConfig } from './config/config-server';
import { Produit } from './produits/produit.entity';
import { Commande, LigneCommande } from './commandes/commande.entity';
import { ProduitsController } from './produits/produits.controller';
import { ProduitsService } from './produits/produits.service';
import { CommandesController } from './commandes/commandes.controller';
import { CommandesService } from './commandes/commandes.service';
import { AlerteStockService } from './alertes/alerte-stock.service';
import { ActuatorController } from './common/actuator.controller';
import { ProblemDetailFilter } from './common/problem-detail.filter';
import { SeedService } from './common/seed.service';
import { JwtStrategy } from './security/jwt.strategy';
import { JwtAuthGuard, RolesGuard } from './security/auth.guard';

@Module({
  imports: [
    PassportModule,
    // MySQL : base propre a la Boutique (aucune base partagee). Tables creees/mises a jour par TypeORM.
    TypeOrmModule.forRootAsync({
      useFactory: () => ({
        type: 'mysql',
        host: appConfig.get('boutique.db.host'),
        port: appConfig.getNumber('boutique.db.port'),
        username: appConfig.get('boutique.db.username'),
        password: appConfig.get('boutique.db.password'),
        database: appConfig.get('boutique.db.name'),
        entities: [Produit, Commande, LigneCommande],
        synchronize: true, // equivalent de ddl-auto=update (developpement)
        timezone: 'Z',
      }),
    }),
    TypeOrmModule.forFeature([Produit, Commande, LigneCommande]),
  ],
  controllers: [ProduitsController, CommandesController, ActuatorController],
  providers: [
    ProduitsService, CommandesService, AlerteStockService, SeedService, JwtStrategy,
    // Securite globale : jeton obligatoire, puis controle du role (@Roles)
    { provide: APP_GUARD, useClass: JwtAuthGuard },
    { provide: APP_GUARD, useClass: RolesGuard },
    { provide: APP_FILTER, useClass: ProblemDetailFilter },
  ],
})
export class AppModule {}
