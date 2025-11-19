package com.cardiff.comm.service;

import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.model.CategoryBlockModel;
import com.cardiff.comm.repository.BlockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BlockService {
    private final BlockRepository blockRepository;

    /**
     * Get All Main Street Blocks
     */
    public List<CategoryBlockModel> getMainBlocks() {
        List<BlockDTO> mainCategoryDTOs = blockRepository.findMainStreetBlocks();

        return mainCategoryDTOs.stream()
                .map(CategoryBlockModel::fromDTO)
                .collect(Collectors.toList());
    }
}
