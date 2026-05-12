package com.shift.crm.service;

import com.shift.crm.dto.SellerResponse;
import com.shift.crm.entity.Seller;
import com.shift.crm.entity.Transaction;
import com.shift.crm.enums.PeriodType;
import com.shift.crm.exception.InvalidPeriodException;
import com.shift.crm.repository.SellerRepository;
import com.shift.crm.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AnalyticsService {
    private final SellerRepository sellerRepository;
    private final TransactionRepository transactionRepository;

    public AnalyticsService(SellerRepository sellerRepository, TransactionRepository transactionRepository) {
        this.sellerRepository = sellerRepository;
        this.transactionRepository = transactionRepository;
    }

    public SellerResponse getMostProductiveSeller(PeriodType period, LocalDateTime referenceDate) {
        LocalDateTime[] range = calculatePeriodRange(period, referenceDate);
        List<Object[]> results = sellerRepository.findSellerSumsByPeriod(range[0], range[1]);
        if (results.isEmpty()) throw new InvalidPeriodException("No transactions found for the specified period.");

        Object[] best = results.stream()
                .max(Comparator.comparing(row -> (BigDecimal) row[1]))
                .orElseThrow();

        Seller seller = (Seller) best[0];
        return new SellerResponse(seller.getId(), seller.getName(), seller.getContactInfo(), seller.getRegistrationDate());
    }

    public List<SellerResponse> getSellersBelowThreshold(BigDecimal threshold, PeriodType period, LocalDateTime referenceDate) {
        LocalDateTime[] range = calculatePeriodRange(period, referenceDate);
        List<Object[]> results = sellerRepository.findSellerSumsByPeriod(range[0], range[1]);

        return results.stream()
                .filter(row -> ((BigDecimal) row[1]).compareTo(threshold) < 0)
                .map(row -> (Seller) row[0])
                .map(s -> new SellerResponse(s.getId(), s.getName(), s.getContactInfo(), s.getRegistrationDate()))
                .collect(Collectors.toList());
    }

    public LocalDateTime getBestPeriodForSeller(Long sellerId) {
        List<Transaction> txs = transactionRepository.findBySellerId(sellerId);
        if (txs.isEmpty()) throw new InvalidPeriodException("Seller has no transactions.");

        Map<LocalDate, Long> counts = txs.stream()
                .collect(Collectors.groupingBy(t -> t.getTransactionDate().toLocalDate(), Collectors.counting()));

        return counts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey().atStartOfDay())
                .orElseThrow();
    }

    private LocalDateTime[] calculatePeriodRange(PeriodType period, LocalDateTime ref) {
        return switch (period) {
            case DAY -> {
                LocalDate d = ref.toLocalDate();
                yield new LocalDateTime[]{d.atStartOfDay(), d.atTime(LocalTime.MAX)};
            }
            case MONTH -> {
                LocalDate start = ref.withDayOfMonth(1).toLocalDate();
                LocalDate end = start.with(TemporalAdjusters.lastDayOfMonth());
                yield new LocalDateTime[]{start.atStartOfDay(), end.atTime(LocalTime.MAX)};
            }
            case QUARTER -> {
                int quarter = (ref.getMonthValue() - 1) / 3 + 1;
                LocalDate start = LocalDate.of(ref.getYear(), quarter * 3 - 2, 1);
                LocalDate end = start.plusMonths(2).with(TemporalAdjusters.lastDayOfMonth());
                yield new LocalDateTime[]{start.atStartOfDay(), end.atTime(LocalTime.MAX)};
            }
            case YEAR -> {
                LocalDate start = LocalDate.of(ref.getYear(), 1, 1);
                LocalDate end = start.with(TemporalAdjusters.lastDayOfYear());
                yield new LocalDateTime[]{start.atStartOfDay(), end.atTime(LocalTime.MAX)};
            }
        };
    }
}
