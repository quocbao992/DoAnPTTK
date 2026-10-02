package vn.doan.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.doan.domain.Package;
import vn.doan.repository.PackageRepository;

@Service
public class PackageService {
    private final PackageRepository packageRepository;

    public PackageService(PackageRepository packageRepository) {
        this.packageRepository = packageRepository;
    }

    @Transactional(readOnly = true)
    public List<Package> getAllPackages() {
        return packageRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Package> getAllActivePackages(boolean status) {
        return packageRepository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public Optional<Package> getPackageById(String id) {
        validateId(id);
        return packageRepository.findById(id);
    }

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
    public List<Package> getPackagesByDurationRange(long min, long max) {
        if (min <= 0 || max <= 0) {
            throw new IllegalArgumentException("Thời hạn gói phải lớn hơn 0 ngày.");
        }
        if (min > max) {
            throw new IllegalArgumentException("Thời hạn tối thiểu không được lớn hơn thời hạn tối đa.");
        }
        return packageRepository.findByDurationRange(min, max);
    }

    @Transactional
    public void createPackage(Package p) {
        validatePackage(p);
        if (packageRepository.findById(p.getId()).isPresent()) {
            throw new IllegalArgumentException("Mã gói đã tồn tại: " + p.getId());
        }

        packageRepository.save(p);
    }

    @Transactional
    public void updatePackage(Package p) {
        validatePackage(p);
        if (packageRepository.findById(p.getId()).isEmpty()) {
            throw new NoSuchElementException("Không tìm thấy gói có mã: " + p.getId());
        }
        packageRepository.update(p);
    }

    @Transactional
    public void setPackageStatus(String id, boolean status) {
        validateId(id);
        Package p = packageRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy gói có mã: " + id));
        p.setStatus(status);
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

    private void validatePackage(Package p) {
        if (p == null) {
            throw new IllegalArgumentException("Thông tin gói không được để trống.");
        }
        validateId(p.getId());
        if (p.getName() == null || p.getName().isBlank()) {
            throw new IllegalArgumentException("Tên gói không được để trống.");
        }
        if (p.getDurationInDays() <= 0) {
            throw new IllegalArgumentException("Thời hạn gói phải lớn hơn 0 ngày.");
        }
    }

    private void validateId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Mã gói không được để trống.");
        }
    }

}

