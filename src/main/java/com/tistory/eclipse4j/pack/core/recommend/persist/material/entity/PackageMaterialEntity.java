package com.tistory.eclipse4j.pack.core.recommend.persist.material.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "package_material", comment = "외포장재 정보")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PackageMaterialEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "package_material_id", comment = "외포장재 ID")
    private Long packageMaterialId;

    @Column(name = "package_material_code", nullable = false, unique = true, length = 45, comment = "외포장재 코드")
    private String packageMaterialCode;

    @Column(name = "package_material_name", length = 100, comment = "외포장재 명")
    private String packageMaterialName;

    @Column(name = "package_material_category", length = 50, comment = "외포장재 카테고리")
    private String packageMaterialCategory;

    @Column(name = "package_material_type", length = 50, comment = "외포장재 타입")
    private String packageMaterialType;

    @Column(name = "width", precision = 20, scale = 3, comment = "가로")
    private BigDecimal width;

    @Column(name = "length", precision = 20, scale = 3, comment = "세로")
    private BigDecimal length;

    @Column(name = "height", precision = 20, scale = 3, comment = "높이")
    private BigDecimal height;

    @Column(name = "volume", precision = 20, scale = 3, comment = "부피")
    private BigDecimal volume;

    @Column(name = "price", comment = "가격")
    private Integer price;

    @Column(name = "image_url", length = 255, comment = "이미지 URL")
    private String imageUrl;

    @Column(name = "created_by", length = 100, comment = "생성자")
    private String createdBy;

    @Column(name = "created_at", nullable = false, comment = "생성일시")
    private LocalDateTime createdAt;

    @Column(name = "updated_by", length = 100, comment = "수정자")
    private String updatedBy;

    @Column(name = "updated_at", nullable = false, comment = "수정일시")
    private LocalDateTime updatedAt;
}