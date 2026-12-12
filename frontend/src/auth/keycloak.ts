import Keycloak from "keycloak-js";

export const keycloak = new Keycloak({
    url: 'http://localhost:8070',
    realm: 'raspberry',
    clientId: 'raspberry-frontend'
});