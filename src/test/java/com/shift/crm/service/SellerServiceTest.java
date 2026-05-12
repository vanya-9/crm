package com.shift.crm.service;

import com.shift.crm.dto.SellerRequest;
import com.shift.crm.dto.SellerResponse;
import com.shift.crm.entity.Seller;
import com.shift.crm.exception.ResourceNotFoundException;
import com.shift.crm.repository.SellerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SellerServiceTest {

    @Mock private SellerRepository sellerRepository;
    @InjectMocks private SellerService sellerService;

    private Seller seller;
    private SellerRequest request;

    @BeforeEach
    void setUp() {
        seller = new Seller("Test Seller", "test@example.com");
        request = new SellerRequest("Updated Name", "updated@example.com");
    }

    @Test
    void getAllSellers_returnsActiveSellers() {
        when(sellerRepository.findAllActive()).thenReturn(List.of(seller));
        List<SellerResponse> result = sellerService.getAllSellers();
        assertEquals(1, result.size());
        assertEquals("Test Seller", result.get(0).name());
    }

    @Test
    void getSellerById_found_returnsResponse() {
        when(sellerRepository.findActiveById(1L)).thenReturn(seller);
        SellerResponse result = sellerService.getSellerById(1L);
        assertEquals("Test Seller", result.name());
    }

    @Test
    void getSellerById_notFound_throwsException() {
        when(sellerRepository.findActiveById(999L)).thenReturn(null);
        assertThrows(ResourceNotFoundException.class, () -> sellerService.getSellerById(999L));
    }

    @Test
    void createSeller_savesAndReturnsResponse() {
        Seller savedSeller = new Seller(request.name(), request.contactInfo());
        when(sellerRepository.save(any(Seller.class))).thenReturn(savedSeller);
        
        SellerResponse result = sellerService.createSeller(request);
        
        ArgumentCaptor<Seller> captor = ArgumentCaptor.forClass(Seller.class);
        verify(sellerRepository).save(captor.capture());
        Seller captured = captor.getValue();
        assertEquals(request.name(), captured.getName());
        assertEquals(request.contactInfo(), captured.getContactInfo());
        
        assertEquals(request.name(), result.name());
        assertEquals(request.contactInfo(), result.contactInfo());
    }

    @Test
    void updateSeller_found_updatesAndReturns() {
        when(sellerRepository.findActiveById(1L)).thenReturn(seller);
        Seller updatedSeller = new Seller(request.name(), request.contactInfo());
        when(sellerRepository.save(any(Seller.class))).thenReturn(updatedSeller);
        
        SellerResponse result = sellerService.updateSeller(1L, request);
        
        verify(sellerRepository).save(any(Seller.class));
        assertEquals(request.name(), result.name());
        assertEquals(request.contactInfo(), result.contactInfo());
    }

    @Test
    void updateSeller_notFound_throwsException() {
        when(sellerRepository.findActiveById(999L)).thenReturn(null);
        assertThrows(ResourceNotFoundException.class, () -> sellerService.updateSeller(999L, request));
    }

    @Test
    void deleteSeller_found_marksAsDeleted() {
        when(sellerRepository.findActiveById(1L)).thenReturn(seller);
        sellerService.deleteSeller(1L);
        assertTrue(seller.isDeleted());
        verify(sellerRepository).save(seller);
    }

    @Test
    void deleteSeller_notFound_throwsException() {
        when(sellerRepository.findActiveById(999L)).thenReturn(null);
        assertThrows(ResourceNotFoundException.class, () -> sellerService.deleteSeller(999L));
    }
}