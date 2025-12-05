package com.sixbell.monitoring.modulekpi.api.domain.model.dataoutput;

import com.sixbell.monitoring.modulekpi.api.domain.model.datasource.DataSource;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class DataOutput {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_data_source", nullable = false)
    private DataSource dataSource;

    private String extension;
}