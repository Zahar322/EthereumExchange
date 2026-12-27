package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.api.model.DealApi;
import com.exchange.ethereum.api.model.OfferApi;
import com.exchange.ethereum.domain.model.Account;
import com.exchange.ethereum.domain.model.CryptoCurrencyAccount;
import com.exchange.ethereum.domain.model.Deal;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.jpa.model.DealStatus;
import com.exchange.ethereum.jpa.model.EscrowStatus;
import com.exchange.ethereum.jpa.model.OfferStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final OfferService offerService;
    private final DealService dealService;

    public ReportData buildReport(User user) {
        Account account = user.getAccount();
        Long accountId = account.getId();
        List<OfferApi> offers = offerService.findAllByAccountId(accountId);
        List<Deal> deals = dealService.findAllForAccount(accountId);
        List<DealApi> activeDeals = dealService.findActiveDeals(accountId);

        Map<DealStatus, Long> dealsByStatus = deals.stream()
                .collect(Collectors.groupingBy(Deal::getStatus, Collectors.counting()));
        long activeOffers = offers.stream().filter(o -> o.getStatus() == OfferStatus.ACTIVE).count();
        long cancelledOffers = offers.stream().filter(o -> o.getStatus() == OfferStatus.CANCELLED).count();

        StringBuilder message = new StringBuilder();
        message.append("📊 Отчет\n\n");
        message.append("Кошельки:\n");
        List<CryptoCurrencyAccount> cryptoAccounts = account.getCryptoAccounts();
        if (cryptoAccounts.isEmpty()) {
            message.append("— нет кошельков\n");
        } else {
            for (CryptoCurrencyAccount cryptoAccount : cryptoAccounts) {
                String network = cryptoAccount.getCryptoNetwork() != null ? cryptoAccount.getCryptoNetwork().getName() : "unknown";
                message.append(String.format("• %s: %s\n", network, cryptoAccount.getAddress()));
            }
        }

        message.append("\nОбъявления: ")
                .append(String.format("всего %d, активных %d, отменённых %d\n", offers.size(), activeOffers, cancelledOffers));

        message.append("Сделки: ")
                .append(String.format("всего %d\n", deals.size()));
        message.append(String.format("• ожидают оплаты: %d\n", dealsByStatus.getOrDefault(DealStatus.AWAITING_PAYMENT, 0L)));
        message.append(String.format("• оплачены: %d\n", dealsByStatus.getOrDefault(DealStatus.PAID, 0L)));
        message.append(String.format("• завершены: %d\n", dealsByStatus.getOrDefault(DealStatus.COMPLETED, 0L)));
        message.append(String.format("• отменены: %d\n", dealsByStatus.getOrDefault(DealStatus.CANCELLED, 0L)));

        Map<EscrowStatus, Long> escrowByStatus = deals.stream()
                .filter(deal -> deal.getEscrowStatus() != null)
                .collect(Collectors.groupingBy(Deal::getEscrowStatus, Collectors.counting()));
        message.append(String.format("Эскроу: удерживается %d, возвращено %d, выплачено %d\n",
                escrowByStatus.getOrDefault(EscrowStatus.LOCKED, 0L),
                escrowByStatus.getOrDefault(EscrowStatus.REFUNDED, 0L),
                escrowByStatus.getOrDefault(EscrowStatus.RELEASED, 0L)));

        BigDecimal lockedVolume = deals.stream()
                .filter(deal -> deal.getEscrowStatus() == EscrowStatus.LOCKED && deal.getFiatAmount() != null)
                .map(Deal::getFiatAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        message.append(String.format("Объём в эскроу: %s$\n", format(lockedVolume)));

        if (!activeDeals.isEmpty()) {
            message.append("\nАктивные сделки:\n");
            for (DealApi deal : activeDeals) {
                message.append(formatDealLine(deal)).append("\n");
            }
        }
        return new ReportData(message.toString(), activeDeals);
    }

    public static String formatDealLine(DealApi deal) {
        String role = DealService.ROLE_BUYER.equals(deal.getRole()) ? "покупатель" : "продавец";
        return String.format("#%d %s: %s %s за %s$ (цена %s$, статус %s, эскроу %s, роль: %s)",
                deal.getId(),
                deal.getCryptoCurrencySymbol(),
                format(deal.getCryptoAmount()),
                deal.getCryptoCurrencySymbol(),
                format(deal.getFiatAmount()),
                format(deal.getPrice()),
                deal.getStatus(),
                deal.getEscrowStatus(),
                role);
    }

    public static String format(BigDecimal value) {
        return value == null ? "—" : value.stripTrailingZeros().toPlainString();
    }

    public static class ReportData {
        private final String message;
        private final List<DealApi> activeDeals;

        public ReportData(String message, List<DealApi> activeDeals) {
            this.message = message;
            this.activeDeals = activeDeals;
        }

        public String getMessage() {
            return message;
        }

        public List<DealApi> getActiveDeals() {
            return activeDeals;
        }
    }
}
