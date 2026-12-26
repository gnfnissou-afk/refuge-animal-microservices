package tn.episo.refuge.refuge.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.episo.refuge.refuge.dto.RefugeRequest;
import tn.episo.refuge.refuge.dto.RefugeResponse;
import tn.episo.refuge.refuge.service.RefugeService;

@RestController
@RequestMapping("/api/refuges")
public class RefugeController {

    private final RefugeService refugeService;

    public RefugeController(RefugeService refugeService) {
        this.refugeService = refugeService;
    }

    @GetMapping
    public List<RefugeResponse> list() {
        return refugeService.findAll();
    }

    @GetMapping("/{id}")
    public RefugeResponse get(@PathVariable Long id) {
        return refugeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public RefugeResponse create(@Valid @RequestBody RefugeRequest request) {
        return refugeService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RefugeResponse update(@PathVariable Long id, @Valid @RequestBody RefugeRequest request) {
        return refugeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        refugeService.delete(id);
    }
}
