/**
 * Client du Config Server (equivalent de spring.config.import=optional:configserver:...).
 *
 * Au demarrage, la Boutique lit GET {CONFIG_SERVER_URL}/boutique-service/default :
 *   - config/boutique-service.properties  (propre a la Boutique, prioritaire)
 *   - config/application.properties       (commun : Eureka, Keycloak, RabbitMQ...)
 * Comme "optional:" chez Spring : si le Config Server est arrete, on garde les valeurs par defaut.
 */
export const APP_NAME = 'boutique-service';

export class AppConfig {
  private props = new Map<string, string>();
  sources: string[] = [];

  /** Valeurs utilisees si le Config Server ne repond pas */
  private static readonly DEFAUTS: Record<string, string> = {
    'server.port': '8088',
    'eureka.client.service-url.defaultZone': 'http://localhost:8761/eureka',
    'eureka.instance.ip-address': '127.0.0.1',
    'spring.security.oauth2.resourceserver.jwt.issuer-uri': 'http://localhost:8180/realms/GymFlow',
    'boutique.db.host': 'localhost',
    'boutique.db.port': '3306',
    'boutique.db.name': 'boutique_db',
    'boutique.db.username': 'root',
    'boutique.db.password': '',
    'boutique.stock.seuil-alerte': '5',
    'boutique.alerte.email-admin': 'admin@gymflow.tn',
    'gymflow.security.enabled': 'true',
    'welcome.message': 'Welcome to Boutique MS',
  };

  get(key: string): string {
    const v = this.props.get(key) ?? AppConfig.DEFAUTS[key] ?? '';
    return this.resoudre(v);
  }

  getNumber(key: string): number {
    return Number(this.get(key));
  }

  getBoolean(key: string): boolean {
    return this.get(key).toLowerCase() === 'true';
  }

  /** Charge (ou recharge, pour /actuator/refresh) la configuration depuis le Config Server. */
  async charger(): Promise<string[]> {
    const url = `${process.env.CONFIG_SERVER_URL ?? 'http://localhost:8888'}/${APP_NAME}/default`;
    const avant = new Map(this.props);
    try {
      const res = await fetch(url, { signal: AbortSignal.timeout(5000) });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const body: any = await res.json();
      const nouvelles = new Map<string, string>();
      // propertySources : la premiere source est prioritaire, on applique donc de la derniere a la premiere
      const sources: any[] = body.propertySources ?? [];
      [...sources].reverse().forEach((s) =>
        Object.entries(s.source ?? {}).forEach(([k, v]) => nouvelles.set(k, String(v))));
      this.props = nouvelles;
      this.sources = sources.map((s) => s.name);
      console.log(`[Config Server] configuration chargee depuis ${url} (${this.sources.length} source(s))`);
    } catch (e: any) {
      console.warn(`[Config Server] injoignable (${url} : ${e.message}) : valeurs par defaut utilisees`);
    }
    // Cles modifiees (comme la reponse de /actuator/refresh de Spring)
    const cles = new Set([...avant.keys(), ...this.props.keys()]);
    return [...cles].filter((k) => avant.get(k) !== this.props.get(k));
  }

  /** ${VAR:defaut} -> variable d'environnement VAR, sinon defaut (comme Spring). */
  private resoudre(v: string): string {
    return v.replace(/\$\{([^:}]+)(?::([^}]*))?\}/g, (_m, nom: string, def?: string) => process.env[nom] ?? def ?? '');
  }
}

/** Instance unique, chargee dans main.ts avant le demarrage de NestJS */
export const appConfig = new AppConfig();
