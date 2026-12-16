
package com.scholarshipsync.core.service;

import com.scholarshipsync.core.model.domain.Advertisement;
import com.scholarshipsync.core.model.domain.EligibilityCriteria;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.repository.interfaces.ScholarshipRepository;
import com.scholarshipsync.core.repository.interfaces.EligibilityRepository;
import com.scholarshipsync.core.repository.interfaces.AdvertisementRepository;

import java.util.ArrayList;
import java.util.List;

public class ScholarshipService {

    private final ScholarshipRepository scholarshipRepository;
    private final EligibilityRepository eligibilityRepository;
    private final AdvertisementRepository advertisementRepository;

    private final List<Scholarship> scholarships = new ArrayList<>();
    private final List<Advertisement> advertisements = new ArrayList<>();

    public ScholarshipService() {
        this(null, null, null);
    }

    public ScholarshipService(
            ScholarshipRepository scholarshipRepository,
            EligibilityRepository eligibilityRepository,
            AdvertisementRepository advertisementRepository) {

        this.scholarshipRepository = scholarshipRepository;
        this.eligibilityRepository = eligibilityRepository;
        this.advertisementRepository = advertisementRepository;
    }

    public List<Scholarship> getAll() {

        if (scholarshipRepository != null) {

            List<Scholarship> result =
                    scholarshipRepository.findAll();

            for (Scholarship s : result) {

                EligibilityCriteria criteria =
                        eligibilityRepository.findByScholarshipId(s.getId());

                if (criteria != null && criteria.isDefined()) {

                    s.getCriteria().set(
                            criteria.getMinCgpa(),
                            criteria.getMaxIncome(),
                            criteria.getDocuments()
                    );
                }
            }

            return result;
        }

        return new ArrayList<>(scholarships);
    }

    public Scholarship find(String id) {

        if (scholarshipRepository != null) {

            Scholarship s = scholarshipRepository.findById(id);

            if (s != null) {

                EligibilityCriteria criteria =
                        eligibilityRepository.findByScholarshipId(id);

                if (criteria != null && criteria.isDefined()) {

                    s.getCriteria().set(
                            criteria.getMinCgpa(),
                            criteria.getMaxIncome(),
                            criteria.getDocuments()
                    );
                }
            }

            return s;
        }

        for (Scholarship s : scholarships) {

            if (s.getId().equals(id)) {
                return s;
            }
        }

        return null;
    }

    public boolean titleExists(String title, String exceptId) {

        if (scholarshipRepository != null) {
            return scholarshipRepository.existsByTitle(title, exceptId);
        }

        for (Scholarship s : scholarships) {

            if (s.getTitle().equalsIgnoreCase(title.trim())
                    && !s.getId().equals(exceptId)) {

                return true;
            }
        }

        return false;
    }

    public void save(Scholarship scholarship) {

        if (scholarship.getId() == null
                || scholarship.getId().trim().isEmpty()) {

            int next = 1;

            if (scholarshipRepository != null) {

                List<Scholarship> existing =
                        scholarshipRepository.findAll();

                for (Scholarship s : existing) {
                    next = Math.max(next, numberPart(s.getId()) + 1);
                }

            } else {

                next = nextScholarshipNumber();
            }

            scholarship.setId(
                    "SCH-" + String.format("%03d", next));
        }

        if (scholarshipRepository != null) {

            scholarshipRepository.save(scholarship);

            eligibilityRepository.save(
                    scholarship.getId(),
                    scholarship.getCriteria()
            );

            return;
        }

        int index = indexOf(scholarship.getId());

        if (index >= 0) {
            scholarships.set(index, scholarship);
        } else {
            scholarships.add(scholarship);
        }
    }

    public void delete(String id) {

        if (scholarshipRepository != null) {
            scholarshipRepository.delete(id);
            return;
        }

        Scholarship s = find(id);

        if (s != null) {

            scholarships.remove(s);

            Advertisement ad = findAdvertisementFor(id);

            if (ad != null) {
                advertisements.remove(ad);
            }
        }
    }

    public List<Advertisement> getAdvertisements() {

        if (advertisementRepository != null) {
            return advertisementRepository.findAll();
        }

        return new ArrayList<>(advertisements);
    }

    public Advertisement findAdvertisementFor(String scholarshipId) {

        if (advertisementRepository != null) {
            return advertisementRepository.findByScholarshipId(scholarshipId);
        }

        for (Advertisement ad : advertisements) {

            if (ad.getScholarshipId().equals(scholarshipId)) {
                return ad;
            }
        }

        return null;
    }

    public boolean isPublished(String scholarshipId) {

        Advertisement ad = findAdvertisementFor(scholarshipId);

        return ad != null && ad.isPublished();
    }

    public Advertisement saveAdvertisement(
            String scholarshipId,
            String text,
            boolean publish) {

        Advertisement ad = findAdvertisementFor(scholarshipId);

        if (ad == null) {

            ad = new Advertisement(
                    "ADV-" + String.format("%03d",
                            nextAdvertisementNumber()),
                    scholarshipId,
                    text,
                    publish
            );

        } else {

            ad.setText(text);
            ad.setPublished(publish);
        }

        if (advertisementRepository != null) {

            advertisementRepository.save(ad);

        } else if (!advertisements.contains(ad)) {

            advertisements.add(ad);
        }

        return ad;
    }

    public void addAdvertisementDirect(Advertisement ad) {

        if (advertisementRepository != null) {
            advertisementRepository.save(ad);
        } else {
            advertisements.add(ad);
        }
    }

    private int indexOf(String id) {

        for (int i = 0; i < scholarships.size(); i++) {

            if (scholarships.get(i).getId().equals(id)) {
                return i;
            }
        }

        return -1;
    }

    private int nextScholarshipNumber() {

        int max = 0;

        for (Scholarship s : scholarships) {
            max = Math.max(max, numberPart(s.getId()));
        }

        return max + 1;
    }

    // FIX: Read existing advertisement IDs from MySQL.
    private int nextAdvertisementNumber() {

        int max = 0;

        List<Advertisement> existing;

        if (advertisementRepository != null) {

            existing = advertisementRepository.findAll();

        } else {

            existing = advertisements;
        }

        for (Advertisement ad : existing) {

            max = Math.max(max, numberPart(ad.getId()));
        }

        return max + 1;
    }

    private int numberPart(String id) {

        if (id == null || !id.contains("-")) {
            return 0;
        }

        try {

            return Integer.parseInt(
                    id.substring(id.indexOf('-') + 1)
            );

        } catch (NumberFormatException e) {

            return 0;
        }
    }
}
