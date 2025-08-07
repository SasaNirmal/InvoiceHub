package com.example.InvoiceHub.controller;

import com.example.InvoiceHub.dto.ApiResponse;
import com.example.InvoiceHub.dto.ClientResponse;
import com.example.InvoiceHub.entity.Client;
import com.example.InvoiceHub.entity.User;
import com.example.InvoiceHub.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/clients")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ClientController {

    @Autowired
    private ClientService clientService;

    @GetMapping
    public ResponseEntity<ApiResponse> getAllClients(Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            List<ClientResponse> clients = clientService.getAllClients(user);
            return ResponseEntity.ok(ApiResponse.success("Clients retrieved successfully", clients));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to retrieve clients: " + e.getMessage()));
        }
    }

    @GetMapping("/paginated")
    public ResponseEntity<ApiResponse> getAllClientsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String search,
            Authentication authentication) {

        try {
            User user = (User) authentication.getPrincipal();
            Sort sort = sortDir.equalsIgnoreCase("desc") ?
                    Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<ClientResponse> clients;
            if (search != null && !search.trim().isEmpty()) {
                clients = clientService.searchClients(user, search, pageable);
            } else {
                clients = clientService.getAllClientsPaginated(user, pageable);
            }

            return ResponseEntity.ok(ApiResponse.success("Clients retrieved successfully", clients));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to retrieve clients: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getClientById(@PathVariable Long id, Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            Optional<ClientResponse> client = clientService.getClientById(id, user);

            return client.map(clientResponse -> ResponseEntity.ok(ApiResponse.success("Client retrieved successfully", clientResponse))).orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to retrieve client: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createClient(@Valid @RequestBody Client client, Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            ClientResponse createdClient = clientService.createClient(client, user);
            return ResponseEntity.ok(ApiResponse.success("Client created successfully", createdClient));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to create client: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateClient(
            @PathVariable Long id,
            @Valid @RequestBody Client client,
            Authentication authentication) {

        try {
            User user = (User) authentication.getPrincipal();
            ClientResponse updatedClient = clientService.updateClient(id, client, user);
            return ResponseEntity.ok(ApiResponse.success("Client updated successfully", updatedClient));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to update client: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteClient(@PathVariable Long id, Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            clientService.deleteClient(id, user);
            return ResponseEntity.ok(ApiResponse.success("Client deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to delete client: " + e.getMessage()));
        }
    }
}
