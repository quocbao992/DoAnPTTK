package vn.doan.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.ArrayList;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.doan.dto.request.PackageRequest;
import vn.doan.dto.response.PackageResponse;
import vn.doan.domain.Package;
import vn.doan.repository.PackageRepository;

@Service
public class PackageService {
    private final PackageRepository packageRepository;

    public PackageService(PackageRepository packageRepository) {
        this.packageRepository = packageRepository;
    }

    @Transactional(readOnly = true)
    public List<PackageResponse> getAllPackages() {
        List<Package> packages = packageRepository.findAll();
        return convertPackagesToResponses(packages);
    }

    @Transactional(readOnly = true)
    public List<PackageResponse> getAllPackagesByStatus(boolean status) {
        List<Package> packages = packageRepository.findByStatus(status);
        return convertPackagesToResponses(packages);
    }
    @Transactional(readOnly = true)
    public List<PackageResponse> getAllActivePackage() {
        List<Package> packages = packageRepository.findAllActivePackages();
        return convertPackagesToResponses(packages);
    }

    @Transactional(readOnly = true)
    public PackageResponse getPackageById(String id) {
        Package pac = getActivePackageById(id);
        return convertPackageToResponse(pac);
    }

    @Transactional(readOnly = true)
    public Package getActivePackageById(String id) {
        validateId(id);
        Package p = packageRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy gói có mã: " + id));
        if (!p.isStatus()) {
            throw new IllegalStateException("Gói tập hiện không hoạt động: " + id);
        }
        return p;
    }

    @Transactional(readOnly = true)
    public List<PackageResponse> getPackagesByDurationRange(long min, long max) {
        if (min <= 0 || max <= 0) {
            throw new IllegalArgumentException("Thời hạn gói phải lớn hơn 0 ngày.");
        }
        if (min > max) {
            throw new IllegalArgumentException("Thời hạn tối thiểu không được lớn hơn thời hạn tối đa.");
        }
        List<Package> packages = packageRepository.findByDurationRange(min, max);
        return convertPackagesToResponses(packages);
    }

    @Transactional
    public String createPackage(PackageRequest p) {
        
        if(p == null) {
            throw new IllegalArgumentException("Thông tin gói không được để trống");
        }

        String id = "PKG_" + UUID.randomUUID().toString().substring(0,8);

        Package pac = new Package();
        pac.setId(id);
        pac.setDescription(p.getDescription());
        pac.setDurationInDays(p.getDurationInDays() != null ? p.getDurationInDays() : 0);
        pac.setName(p.getName());
        pac.setPrice(p.getPrice() != null ? p.getPrice() : 0);
        pac.activate();

        validatePackage(pac);
        packageRepository.save(pac);
        return id;
    }

    @Transactional
    public void updatePackage(String id,PackageRequest p) {
        validateId(id);

        if(p == null) {throw new IllegalArgumentException("Thông tin gói không được để trống");}

        Package pac = packageRepository.findById(id).orElseThrow(() ->
            new NoSuchElementException("Không tìm thấy gói có mã: " + id)
        );

        if (p.getDescription() != null) {
            pac.setDescription(p.getDescription());
        }
        if (p.getDurationInDays() != null) {
            pac.setDurationInDays(p.getDurationInDays());
        }
        if (p.getName() != null && !p.getName().isBlank()) {
            pac.setName(p.getName());
        }
        if (p.getPrice() != null) {
            pac.setPrice(p.getPrice());
        }

        validatePackage(pac);
        packageRepository.update(pac);
    }

    @Transactional
    public void setPackageStatus(String id, boolean status) {
        validateId(id);
        Package p = packageRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy gói có mã: " + id));
        if(status) {
            p.activate();
        } else {
            p.deactivate();
        }
        packageRepository.update(p);
    }

    @Transactional
    public void deletePackage(String id) {
        validateId(id);
        if (packageRepository.findById(id).isEmpty()) {
            throw new NoSuchElementException("Không tìm thấy gói có mã: " + id);
        }
        packageRepository.delete(id);
    }

    private PackageResponse convertPackageToResponse(Package p) {
        return new PackageResponse(p);
    }
    private List<PackageResponse> convertPackagesToResponses(List<Package> p) {
        List<PackageResponse> responses = new ArrayList<>();

        for(Package pac : p) {
            PackageResponse packagereponse = convertPackageToResponse(pac);
            responses.add(packagereponse);
        }
        return responses;
    }

    private void validatePackage(Package p) {
        if (p == null) {
            throw new IllegalArgumentException("Thông tin gói không được để trống.");
        }
        p.validate();
    }

    private void validateId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Mã gói không được để trống.");
        }
    }

}

