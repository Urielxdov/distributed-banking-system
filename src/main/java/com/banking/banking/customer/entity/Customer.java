package com.banking.banking.customer.entity;

import com.banking.banking.customer.domain.CustomerRules;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "customer")
@Getter
@Setter
@NoArgsConstructor
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "client_id")
    @Setter(AccessLevel.NONE)
    private UUID clientId;

    @Column(name = "first_name", length = 100, comment = "Nombre(s)")
    private String firstName;
    @Column(name = "last_name", length = 100, comment = "Apellidos")
    private String lastName;

    @Column(name = "birth_date", comment = "Fecha de nacimiento")
    private LocalDate birthDate;

    @Column(name = "email", length = 150, unique = true, comment = "Correo electronico")
    private String email;
    @Column(name = "phone", length = 20, comment = "Telefono")
    private String phone;

    @Column(name = "curp", length = 18, unique = true, comment = "CURP mexicana")
    private String curp;

    @Column(name =  "rfc", length = 13, unique = true, comment = "RFC")
    private String rfc;

    @Column(name = "street", length = 150, comment = "Calle y numero")
    private String street;

    @Column(name = "city", length = 150, comment = "Ciudad")
    private String city;

    @Column(name = "state", length = 100, comment = "Estado")
    private String state;

    @Column(name = "postal_code", length = 5, comment = "Codigo postal")
    private String postalCode;

    @Column(name = "country", length = 2, comment = "Pais")
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, comment = "Estado del cliente")
    private StatusCustomer status;

    @Column(name = "created_at", comment = "Fecha de registro")
    private LocalDateTime createdAt;

    @Column(name = "updated_at", comment = "Ultima actualizacion")
    private LocalDateTime updatedAt;

    public Customer(
            String firstName,
            String lastName,
            LocalDate birthDate,
            String email,
            String phone,
            String curp,
            String rfc,
            String street,
            String city,
            String state,
            String postalCode,
            String country) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.email = CustomerRules.validateEmail(email);
        this.phone = CustomerRules.validatePhone(phone);
        this.curp = CustomerRules.validateCurp(curp);
        this.rfc = CustomerRules.validateRfc(rfc);
        this.street = street;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.country = country;
        this.status = StatusCustomer.ACTIVE;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = createdAt;
    }

    public void setEmail(String email) {
        this.email = CustomerRules.validateEmail(email);
    }

    public void setPhone(String phone) {
        this.phone = CustomerRules.validatePhone(phone);
    }

    public void setCurp(String curp) {
        this.curp = CustomerRules.validateCurp(curp);
    }

    public void setRfc(String rfc) {
        this.rfc = CustomerRules.validateRfc(rfc);
    }
}
