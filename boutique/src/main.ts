import 'reflect-metadata';
import { NestFactory } from '@nestjs/core';
import { ValidationPipe } from '@nestjs/common';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';
import { createConnection } from 'mysql2/promise';
import { appConfig } from './config/config-server';
import { demarrerEureka } from './discovery/eureka';

/**
 * GymFlow - Microservice 7 : Boutique (NestJS).
 * Ordre de demarrage identique aux services Spring : Config Server -> base -> API -> Eureka.
 */
async function bootstrap() {
  // 1) Configuration centralisee (Config Server, optionnel)
  await appConfig.charger();

  // 2) Base MySQL creee si absente (comme createDatabaseIfNotExist=true)
  const db = appConfig.get('boutique.db.name');
  const cnx = await createConnection({
    host: appConfig.get('boutique.db.host'), port: appConfig.getNumber('boutique.db.port'),
    user: appConfig.get('boutique.db.username'), password: appConfig.get('boutique.db.password'),
  });
  await cnx.query(`CREATE DATABASE IF NOT EXISTS \`${db}\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci`);
  await cnx.end();

  // 3) Application NestJS
  const app = await NestFactory.create(AppModule());
  app.useGlobalPipes(new ValidationPipe({ whitelist: true, transform: true, transformOptions: { enableImplicitConversion: false } }));

  // 4) Swagger : /swagger-ui.html et /v3/api-docs (memes chemins que les services Spring, pour la Gateway)
  const doc = SwaggerModule.createDocument(app, new DocumentBuilder()
    .setTitle('GymFlow - Boutique')
    .setDescription('Microservice 7 (NestJS) : catalogue de produits, stock et commandes')
    .setVersion('1.0')
    .addBearerAuth()
    .build());
  SwaggerModule.setup('swagger-ui.html', app, doc, { jsonDocumentUrl: 'v3/api-docs' });

  const port = Number(process.env.SERVER_PORT ?? appConfig.getNumber('server.port'));
  await app.listen(port);
  console.log(`Boutique demarree : http://localhost:${port}  (Swagger : /swagger-ui.html)`);

  // 5) Enregistrement Eureka (BOUTIQUE-SERVICE)
  const eureka = demarrerEureka(port);
  const arreter = () => eureka.stop(() => process.exit(0));
  process.on('SIGINT', arreter);
  process.on('SIGTERM', arreter);
}

function AppModule() {
  // import tardif : la configuration doit etre chargee avant la lecture des decorateurs TypeORM
  return require('./app.module').AppModule;
}

bootstrap();
