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

/**
 * Service layer for block business logic
 * Intermediate layer between Repository and Controller
 * - Data retrieval and transformation
 * - Business logic processing
 * - Transaction management
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BlockService {
    private final BlockRepository blockRepository;

    /**
     * Fetches and transforms all Main Street blocks
     * @return List of Main Street Block Models
     */
    public List<CategoryBlockModel> getMainBlocks() {
        List<BlockDTO> mainCategoryDTOs = blockRepository.findMainStreetBlocks();

        return mainCategoryDTOs.stream()
                .map(CategoryBlockModel::fromDTO)
                .collect(Collectors.toList());
    }
}
