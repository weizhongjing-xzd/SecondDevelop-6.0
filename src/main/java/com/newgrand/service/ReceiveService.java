package com.newgrand.service;

import com.newgrand.domain.dto.CustomDTO;
import com.newgrand.domain.dto.PFormSjglModel;
import com.newgrand.domain.dto.ProjectDTO;
import com.newgrand.domain.model.I8ReturnModel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ReceiveService {

    I8ReturnModel saveSjgl(PFormSjglModel pFormSjglModel);

    I8ReturnModel saveProject(ProjectDTO projectDTO);

    I8ReturnModel getCustom(List<CustomDTO> customDTOList);

}
