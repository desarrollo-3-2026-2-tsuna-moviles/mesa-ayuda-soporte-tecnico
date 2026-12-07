interface RuntimeConfig {
  keycloakUrl?: string;
  tiquetesApiUrl?: string;
  plazosApiUrl?: string;
}

const env = (globalThis as { __APP_CONFIG__?: RuntimeConfig }).__APP_CONFIG__;

/** Direcciones del sistema: en Docker/k8s vienen de env.js; en local usan los valores por defecto. */
export const CONFIG = {
  keycloak: {
    url: env?.keycloakUrl || 'http://localhost:8080',
    realm: 'mesa-ayuda',
    clientId: 'mesa-ayuda-web',
  },
  // El interceptor solo agrega el token a las peticiones hacia estas direcciones
  apis: [
    env?.tiquetesApiUrl || 'http://localhost:8081',
    env?.plazosApiUrl || 'http://localhost:8082',
  ],
};
