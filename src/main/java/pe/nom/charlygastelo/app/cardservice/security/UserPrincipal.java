package pe.nom.charlygastelo.app.cardservice.security;

import java.util.List;

public record UserPrincipal(
        String userId,
        String customerId,
        List<String> roles
) { }
