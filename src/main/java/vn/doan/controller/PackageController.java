package vn.doan.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import vn.doan.dto.request.PackageRequest;
import vn.doan.dto.response.PackageResponse;
import vn.doan.service.PackageService;

@RestController
@RequestMapping("/api/package")
public class PackageController {
    private final PackageService packageService;

    public PackageController(PackageService packageService) {
        this.packageService = packageService;
    }

    // cho admin
    @GetMapping("/admin")
    public ResponseEntity<List<PackageResponse>> getAllPackage() {
        return ResponseEntity.ok(packageService.getAllPackages());
    }

    @GetMapping("/admin/status/{status}")
    public ResponseEntity<List<PackageResponse>> getPackagesByStatus(
            @PathVariable boolean status) {
        return ResponseEntity.ok(packageService.getAllPackagesByStatus(status));
    }

    // cho khach hang
    @GetMapping
    public ResponseEntity<List<PackageResponse>> getAllActivePackage() {
        return ResponseEntity.ok(packageService.getAllActivePackage());
    }

    @GetMapping("/{packageId}")
    public ResponseEntity<PackageResponse> getPackage(@PathVariable String packageId) {
        return ResponseEntity.ok(packageService.getPackageById(packageId));
    }

    @GetMapping("/admin/duration")
    public ResponseEntity<List<PackageResponse>> getPackagesByDuration(
            @RequestParam long min,
            @RequestParam long max) {
        return ResponseEntity.ok(packageService.getPackagesByDurationRange(min, max));
    }

    @PostMapping("/admin/create")
    public ResponseEntity<Map<String, String>> createPackage(
            @RequestBody PackageRequest request) {
        String id = packageService.createPackage(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Tạo gói tập thành công!", "id", id));
    }

    @PutMapping("/admin/update/{packageId}")
    public ResponseEntity<Map<String, String>> updatePackage(
            @PathVariable String packageId,
            @RequestBody PackageRequest request) {
        packageService.updatePackage(packageId, request);
        return ResponseEntity.ok(Map.of("message", "Cập nhật gói tập thành công!"));
    }

    @PutMapping("/admin/status/{packageId}")
    public ResponseEntity<Map<String, String>> updatePackageStatus(
            @PathVariable String packageId,
            @RequestParam boolean active) {
        packageService.setPackageStatus(packageId, active);
        return ResponseEntity.ok(Map.of("message", "Cập nhật trạng thái gói tập thành công!"));
    }
}
