package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto;

public record CustomerResponse (
    String id,
    String customerType,
    String documentType,
    String documentNumber,
    String name,
    String lastName,
    String email,
    String phone,
    boolean active,
    String status
) { }
