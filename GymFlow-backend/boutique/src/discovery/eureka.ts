import { Eureka } from 'eureka-js-client';
import { APP_NAME, appConfig } from '../config/config-server';

/**
 * Enregistrement dans Eureka (equivalent de spring-cloud-starter-netflix-eureka-client).
 * Le nom BOUTIQUE-SERVICE permet a la Gateway (lb://BOUTIQUE-SERVICE) et a Nutrition (OpenFeign)
 * de trouver la Boutique sans adresse ecrite en dur.
 */
export function demarrerEureka(port: number): Eureka {
  const ip = appConfig.get('eureka.instance.ip-address') || '127.0.0.1';
  const zone = appConfig.get('eureka.client.service-url.defaultZone').replace(/\/$/, '');
  const base = `http://${ip}:${port}`;

  const client = new Eureka({
    instance: {
      app: APP_NAME.toUpperCase(),
      instanceId: `${ip}:${APP_NAME}:${port}`,
      hostName: ip, // comme prefer-ip-address=true des services Spring
      ipAddr: ip,
      port: { $: port, '@enabled': true },
      vipAddress: APP_NAME,
      statusPageUrl: `${base}/welcome`,
      healthCheckUrl: `${base}/actuator/health`,
      homePageUrl: `${base}/`,
      dataCenterInfo: { '@class': 'com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo', name: 'MyOwn' },
    } as any,
    eureka: {
      serviceUrls: { default: [`${zone}/apps/`] },
      registryFetchInterval: 30000,
      maxRetries: 10,
      requestRetryDelay: 3000,
    } as any,
    // Journal court : une ligne par probleme (Eureka arrete, etc.)
    logger: {
      debug: () => {}, info: () => {},
      warn: (m: any) => console.warn('[Eureka]', String(m).split('\n')[0]),
      error: (m: any) => console.error('[Eureka]', String(m).split('\n')[0]),
    } as any,
  });

  client.start((err?: Error) => {
    if (err) console.error(`[Eureka] enregistrement impossible : ${err.message}`);
    else console.log(`[Eureka] ${APP_NAME.toUpperCase()} enregistre (${base}) aupres de ${zone}`);
  });
  return client;
}
