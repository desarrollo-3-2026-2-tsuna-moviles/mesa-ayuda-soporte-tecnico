/** Direcciones del sistema cuando se corre en local o con Docker Compose. */
export const CONFIG = {
  keycloak: {
    url: 'http://localhost:8080',
    realm: 'mesa-ayuda',
    clientId: 'mesa-ayuda-web',
  },
  // El interceptor solo agrega el token a las peticiones hacia estas direcciones
  apis: ['http://localhost:8081', 'http://localhost:8082'],
};
