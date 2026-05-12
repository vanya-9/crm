package com.shift.crm.service;

import com.shift.crm.dto.SellerRequest;
import com.shift.crm.dto.SellerResponse;
import com.shift.crm.entity.Seller;
import com.shift.crm.exception.ResourceNotFoundException;
import com.shift.crm.repository.SellerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SellerService {
    private final SellerRepository sellerRepository;

    public SellerService(SellerRepository sellerRepository){
        this.sellerRepository = sellerRepository;
    }

    public List<SellerResponse> getAllSellers(){
        return sellerRepository.findAllActive().stream().map(this::toResponse).toList();
    }

    public SellerResponse getSellerById(Long id){
        Seller seller = sellerRepository.findActiveById(id);
        if (seller == null) throw new ResourceNotFoundException("Seller", id);
        return toResponse(seller); 
    }

    @Transactional
    public SellerResponse createSeller(SellerRequest request){
        Seller seller = new Seller(request.name(), request.contactInfo());
        return toResponse(sellerRepository.save(seller));
    }
    @Transactional
    public SellerResponse updateSeller(Long id, SellerRequest request){
        Seller seller = sellerRepository.findActiveById(id);
        if (seller == null) throw new ResourceNotFoundException("Seller", id);
        seller.update(request.name(), request.contactInfo());
        sellerRepository.save(seller);
        return toResponse(seller);
    }

    public void deleteSeller(Long id){
        Seller seller = sellerRepository.findActiveById(id);
        if (seller == null) throw new ResourceNotFoundException("Seller", id);
        seller.markAsDeleted();
        sellerRepository.save(seller);
    }

    private SellerResponse toResponse(Seller s){
        return new SellerResponse(s.getId(), s.getName(), s.getContactInfo(), s.getRegistrationDate());
    }
}
