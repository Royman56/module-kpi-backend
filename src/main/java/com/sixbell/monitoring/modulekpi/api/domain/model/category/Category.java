package com.sixbell.monitoring.modulekpi.api.domain.model.category;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.Kpi;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Boolean status;

    @OneToMany(mappedBy = "category") // Define la relación inversa
    @JsonIgnore
    private List<Kpi> kpis; // Lista de KPIs asociados a esta categoría
}
