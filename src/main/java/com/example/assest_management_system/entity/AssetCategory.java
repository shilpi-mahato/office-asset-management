package com.example.assest_management_system.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="asset_categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AssetCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="category_id")
    private Long id;

    @Column(name="category_name" ,nullable = false,unique = true, length = 50)
    private String categoryName;
}
