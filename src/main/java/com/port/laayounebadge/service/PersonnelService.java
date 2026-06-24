package com.port.laayounebadge.service;

import com.port.laayounebadge.dto.PersonnelRequest;
import com.port.laayounebadge.dto.PersonnelResponse;
import com.port.laayounebadge.entity.Personnel;
import com.port.laayounebadge.exception.BadRequestException;
import com.port.laayounebadge.exception.ResourceNotFoundException;
import com.port.laayounebadge.repository.PersonnelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PersonnelService {

    private final PersonnelRepository personnelRepository;
    private final FileStorageService fileStorageService;

    public PersonnelResponse create(PersonnelRequest request, MultipartFile photo) {
        if (personnelRepository.existsByCin(request.getCin())) {
            throw new BadRequestException("Un personnel avec ce CIN existe déjà: " + request.getCin());
        }
        if (personnelRepository.existsByNumOrdre(request.getNumOrdre())) {
            throw new BadRequestException("Un personnel avec ce numéro d'ordre existe déjà: " + request.getNumOrdre());
        }

        Personnel personnel = Personnel.builder()
                .nomComplet(request.getNomComplet())
                .cin(request.getCin())
                .fonction(request.getFonction())
                .zone(request.getZone())
                .numOrdre(request.getNumOrdre())
                .active(true)
                .build();

        if (photo != null && !photo.isEmpty()) {
            String photoPath = fileStorageService.storePhoto(photo);
            personnel.setPhotoPath(photoPath);
        }

        return toResponse(personnelRepository.save(personnel));
    }

    public List<PersonnelResponse> findAll() {
        return personnelRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public PersonnelResponse findById(Long id) {
        return toResponse(getPersonnelOrThrow(id));
    }

    public PersonnelResponse update(Long id, PersonnelRequest request, MultipartFile photo) {
        Personnel personnel = getPersonnelOrThrow(id);

        if (personnelRepository.existsByCinAndIdNot(request.getCin(), id)) {
            throw new BadRequestException("Un personnel avec ce CIN existe déjà: " + request.getCin());
        }
        if (personnelRepository.existsByNumOrdreAndIdNot(request.getNumOrdre(), id)) {
            throw new BadRequestException("Un personnel avec ce numéro d'ordre existe déjà: " + request.getNumOrdre());
        }

        personnel.setNomComplet(request.getNomComplet());
        personnel.setCin(request.getCin());
        personnel.setFonction(request.getFonction());
        personnel.setZone(request.getZone());
        personnel.setNumOrdre(request.getNumOrdre());

        if (photo != null && !photo.isEmpty()) {
            String photoPath = fileStorageService.storePhoto(photo);
            personnel.setPhotoPath(photoPath);
        }

        return toResponse(personnelRepository.save(personnel));
    }

    public void delete(Long id) {
        Personnel personnel = getPersonnelOrThrow(id);
        personnelRepository.delete(personnel);
    }

    public PersonnelResponse disable(Long id) {
        Personnel personnel = getPersonnelOrThrow(id);
        personnel.setActive(false);
        return toResponse(personnelRepository.save(personnel));
    }

    public PersonnelResponse enable(Long id) {
        Personnel personnel = getPersonnelOrThrow(id);
        personnel.setActive(true);
        return toResponse(personnelRepository.save(personnel));
    }

    public Personnel getPersonnelOrThrow(Long id) {
        return personnelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Personnel introuvable avec l'id: " + id));
    }

    private PersonnelResponse toResponse(Personnel p) {
        return PersonnelResponse.builder()
                .id(p.getId())
                .nomComplet(p.getNomComplet())
                .cin(p.getCin())
                .fonction(p.getFonction())
                .zone(p.getZone())
                .photoPath(p.getPhotoPath())
                .numOrdre(p.getNumOrdre())
                .active(p.getActive())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
