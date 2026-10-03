package vn.doan.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import vn.doan.domain.Package;
import vn.doan.repository.PackageRepository;

class PackageServiceTest {
    private StubPackageRepository packageRepository;
    private PackageService packageService;

    @BeforeEach
    void setUp() {
        packageRepository = new StubPackageRepository();
        packageService = new PackageService(packageRepository);
    }

    @Test
    void getPackagesByDurationRangeReturnsMatchingPackages() {
        Package monthly = packageOf("P01", 30, true);
        packageRepository.packages.add(monthly);

        List<Package> result = packageService.getPackagesByDurationRange(30, 90);

        assertEquals(List.of(monthly), result);
    }

    @Test
    void getPackagesByDurationRangeRejectsInvalidRange() {
        assertThrows(IllegalArgumentException.class,
                () -> packageService.getPackagesByDurationRange(90, 30));
        assertEquals(0, packageRepository.durationSearchCount);
    }

    @Test
    void createPackageRejectsDuplicateId() {
        Package existing = packageOf("P01", 30, true);
        packageRepository.packages.add(existing);

        assertThrows(IllegalArgumentException.class, () -> packageService.createPackage(existing));

        assertEquals(0, packageRepository.saveCount);
    }

    @Test
    void getActivePackageByIdReturnsActivePackage() {
        Package active = packageOf("P01", 30, true);
        packageRepository.packages.add(active);

        assertEquals(active, packageService.getActivePackageById("P01"));
    }

    @Test
    void getActivePackageByIdRejectsInactivePackage() {
        packageRepository.packages.add(packageOf("P01", 30, false));

        assertThrows(IllegalStateException.class,
                () -> packageService.getActivePackageById("P01"));
    }

    @Test
    void createPackageRejectsInvalidDuration() {
        Package invalid = packageOf("P01", 0, true);

        assertThrows(IllegalArgumentException.class, () -> packageService.createPackage(invalid));

        assertEquals(0, packageRepository.saveCount);
    }

    @Test
    void updatePackageUpdatesExistingPackage() {
        Package existing = packageOf("P01", 30, true);
        packageRepository.packages.add(existing);

        packageService.updatePackage(existing);

        assertEquals(1, packageRepository.updateCount);
    }

    @Test
    void updatePackageRejectsMissingPackage() {
        Package missing = packageOf("P01", 30, true);

        assertThrows(NoSuchElementException.class, () -> packageService.updatePackage(missing));

        assertEquals(0, packageRepository.updateCount);
    }

    @Test
    void setPackageStatusUpdatesOnlyExistingPackage() {
        Package existing = packageOf("P01", 30, true);
        packageRepository.packages.add(existing);

        packageService.setPackageStatus("P01", false);

        assertFalse(existing.isStatus());
        assertEquals(1, packageRepository.updateCount);
    }

    @Test
    void setPackageStatusCanActivatePackage() {
        Package existing = packageOf("P01", 30, false);
        packageRepository.packages.add(existing);

        packageService.setPackageStatus("P01", true);

        assertTrue(existing.isActive());
        assertEquals(1, packageRepository.updateCount);
    }

    @Test
    void deletePackageDeletesExistingPackage() {
        Package existing = packageOf("P01", 30, true);
        packageRepository.packages.add(existing);

        packageService.deletePackage("P01");

        assertEquals(1, packageRepository.deleteCount);
        assertEquals(Optional.empty(), packageRepository.findById("P01"));
    }

    private Package packageOf(String id, long durationInDays, boolean status) {
        return new Package(id, "Gói tập", "Mô tả", durationInDays, status);
    }

    private static class StubPackageRepository extends PackageRepository {
        private final List<Package> packages = new ArrayList<>();
        private int durationSearchCount;
        private int saveCount;
        private int updateCount;
        private int deleteCount;

        @Override
        public Optional<Package> findById(String id) {
            return packages.stream().filter(p -> p.getId().equals(id)).findFirst();
        }

        @Override
        public List<Package> findByDurationRange(long min, long max) {
            durationSearchCount++;
            return packages.stream()
                    .filter(p -> p.getDurationInDays() >= min && p.getDurationInDays() <= max)
                    .toList();
        }

        @Override
        public int save(Package p) {
            saveCount++;
            packages.add(p);
            return 1;
        }

        @Override
        public int update(Package p) {
            updateCount++;
            return findById(p.getId()).isPresent() ? 1 : 0;
        }

        @Override
        public int delete(String id) {
            deleteCount++;
            return packages.removeIf(p -> p.getId().equals(id)) ? 1 : 0;
        }
    }
}
