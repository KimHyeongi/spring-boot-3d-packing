package com.tistory.eclipse4j.pack.core.recommend.persist.material.service;

import com.tistory.eclipse4j.pack.core.recommend.persist.material.entity.PackageMaterialEntity;
import com.tistory.eclipse4j.pack.core.recommend.persist.material.repository.PackageMaterialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PackageMaterialService {
    private final PackageMaterialRepository packageMaterialRepository;

    public List<PackageMaterialEntity> findAllPackageMaterialBoxes(){
        return packageMaterialRepository.findAllPackageMaterialBoxes();
    }
}
