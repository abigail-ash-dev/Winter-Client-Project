package com.cardiff.comm.service;

import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.model.BlockModel;
import com.cardiff.comm.model.NavigationBlockModel;
import com.cardiff.comm.model.OrganisationBlockModel;
import com.cardiff.comm.repository.BlockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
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
     * Main Street can have both Navigation and Organisation blocks
     */
    public List<BlockModel> getMainBlocks() {
        List<BlockDTO> mainDTOs = blockRepository.findMainStreetBlocks();

        return mainDTOs.stream()
                .map(dto -> {
                    if ("Organisation".equals(dto.getBlockType())) {
                        return OrganisationBlockModel.fromDTO(dto);
                    } else {
                        return NavigationBlockModel.fromDTO(dto);
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all Secondary Street blocks for a given navigationId
     * - Returns both Navigation and Organisation blocks
     */
    public List<BlockModel> getSecondaryBlocksByNavigationId(Long navigationId) {
        List<BlockDTO> dtos = blockRepository.findSecondaryStreetBlocksByNavigationId(navigationId);
        List<BlockModel> blocks = new ArrayList<>();

        for (BlockDTO dto : dtos) {
            if ("Navigation".equals(dto.getBlockType())) {
                blocks.add(NavigationBlockModel.fromDTO(dto));
            } else if ("Organisation".equals(dto.getBlockType())) {
                blocks.add(OrganisationBlockModel.fromDTO(dto));
            }
        }

        return blocks;
    }

}
