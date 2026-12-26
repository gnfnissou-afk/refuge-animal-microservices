package tn.episo.refuge.refuge.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.episo.refuge.refuge.dto.RefugeRequest;
import tn.episo.refuge.refuge.dto.RefugeResponse;
import tn.episo.refuge.refuge.entity.Refuge;
import tn.episo.refuge.refuge.repository.RefugeRepository;
import tn.episo.refuge.refuge.web.ApiException;

/** Couche métier : elle travaille sur les entités, mais échange uniquement des DTO avec le contrôleur. */
@Service
public class RefugeService {

    private final RefugeRepository refuges;

    public RefugeService(RefugeRepository refuges) {
        this.refuges = refuges;
    }

    @Transactional(readOnly = true)
    public List<RefugeResponse> findAll() {
        return refuges.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RefugeResponse findById(Long id) {
        return toResponse(get(id));
    }

    @Transactional
    public RefugeResponse create(RefugeRequest request) {
        Refuge refuge = new Refuge();
        apply(refuge, request);
        return toResponse(refuges.save(refuge));
    }

    @Transactional
    public RefugeResponse update(Long id, RefugeRequest request) {
        Refuge refuge = get(id);
        apply(refuge, request);
        return toResponse(refuge);
    }

    @Transactional
    public void delete(Long id) {
        if (!refuges.existsById(id)) {
            throw new ApiException(404, "Refuge introuvable.");
        }
        refuges.deleteById(id);
    }

    private Refuge get(Long id) {
        return refuges.findById(id).orElseThrow(() -> new ApiException(404, "Refuge introuvable."));
    }

    private void apply(Refuge refuge, RefugeRequest request) {
        refuge.setNom(request.nom());
        refuge.setVille(request.ville());
        refuge.setAdresse(request.adresse());
        refuge.setTelephone(request.telephone());
        refuge.setCapacite(request.capacite());
    }

    private RefugeResponse toResponse(Refuge refuge) {
        return new RefugeResponse(refuge.getId(), refuge.getNom(), refuge.getVille(), refuge.getAdresse(),
                refuge.getTelephone(), refuge.getCapacite(), refuge.getCreatedAt());
    }
}
