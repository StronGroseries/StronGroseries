package com.groseries.application.service;

import com.groseries.application.dto.MasterListDetailDto;
import com.groseries.application.dto.MasterListSummaryDto;
import com.groseries.domain.repository.GroceryItemRepository;
import com.groseries.domain.repository.GroceryListRepository;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MasterListService {
    private final GroceryListRepository listRepository;
    private final GroceryItemRepository itemRepository;

    public MasterListService(GroceryListRepository listRepository, GroceryItemRepository itemRepository) {
        this.listRepository = listRepository;
        this.itemRepository = itemRepository;
    }

    public List<MasterListSummaryDto> getMasterLists() {
        Map<YearMonth, List<com.groseries.domain.entity.GroceryList>> grouped = listRepository.findAll().stream()
            .collect(Collectors.groupingBy(com.groseries.domain.entity.GroceryList::getMonth));

        return grouped.entrySet().stream()
            .map(entry -> {
                YearMonth ym = entry.getKey();
                List<com.groseries.domain.entity.GroceryList> lists = entry.getValue();
                String storeNames = lists.stream()
                    .map(l -> getStoreNameForList(l))
                    .collect(Collectors.joining(", "));
                BigDecimal total = lists.stream()
                    .flatMap(l -> itemRepository.findByGroceryListId(l.getId()).stream())
                    .map(i -> {
                        BigDecimal price = i.getPriceAtPurchase() != null ? i.getPriceAtPurchase() : BigDecimal.ZERO;
                        return price.multiply(BigDecimal.valueOf(i.getQuantity()));
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                String monthStr = getSpanishMonth(ym.getMonth()) + " " + ym.getYear();
                Long firstListId = lists.isEmpty() ? null : lists.get(0).getId();
                return new MasterListSummaryDto(firstListId, monthStr, storeNames, total);
            })
            .collect(Collectors.toList());
    }

    public MasterListDetailDto getMasterListDetail(String month, int year) {
        java.time.Month m = getMonthFromSpanish(month);
        YearMonth ym = YearMonth.of(year, m);
        List<com.groseries.domain.entity.GroceryList> lists = listRepository.findAll().stream()
            .filter(l -> l.getMonth().equals(ym))
            .collect(Collectors.toList());

        List<MasterListDetailDto.StoreItemsDto> stores = lists.stream()
            .map(list -> {
                String storeName = getStoreNameForList(list);
                String storeColor = getStoreColorForList(list);
                List<com.groseries.domain.entity.GroceryItem> items = itemRepository.findByGroceryListId(list.getId());
                List<MasterListDetailDto.ItemDetailDto> itemDetails = items.stream()
                    .map(i -> {
                        BigDecimal price = i.getPriceAtPurchase() != null ? i.getPriceAtPurchase() : BigDecimal.ZERO;
                        BigDecimal total = price.multiply(BigDecimal.valueOf(i.getQuantity()));
                        return new MasterListDetailDto.ItemDetailDto(i.getProductName(), i.getQuantity(), i.getUnit(), price, total);
                    })
                    .collect(Collectors.toList());
                BigDecimal storeTotal = itemDetails.stream()
                    .map(MasterListDetailDto.ItemDetailDto::total)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                return new MasterListDetailDto.StoreItemsDto(storeName, storeColor, list.getName(), itemDetails, storeTotal);
            })
            .collect(Collectors.toList());

        return new MasterListDetailDto(month + " " + year, stores);
    }

    public void deleteMasterList(String month, int year) {
        java.time.Month m = getMonthFromSpanish(month);
        YearMonth ym = YearMonth.of(year, m);
        listRepository.deleteByMonth(ym);
    }

    public Long getGroceryListIdForMasterList(String month, int year) {
        java.time.Month m = getMonthFromSpanish(month);
        YearMonth ym = YearMonth.of(year, m);
        return listRepository.findAll().stream()
            .filter(l -> l.getMonth().equals(ym))
            .findFirst()
            .map(com.groseries.domain.entity.GroceryList::getId)
            .orElse(null);
    }

    private String getStoreColorForList(com.groseries.domain.entity.GroceryList list) {
        try {
            var storeRepo = com.groseries.infrastructure.database.DatabaseConnection.getInstance();
            var rs = storeRepo.createStatement().executeQuery("SELECT color FROM stores WHERE id = " + list.getStoreId());
            if (rs.next()) return rs.getString("color");
        } catch (Exception ignored) {}
        return null;
    }

    private java.time.Month getMonthFromSpanish(String month) {
        String m = month.toLowerCase();
        if (m.equals("enero") || m.equals("january")) return java.time.Month.JANUARY;
        if (m.equals("febrero") || m.equals("february")) return java.time.Month.FEBRUARY;
        if (m.equals("marzo") || m.equals("march")) return java.time.Month.MARCH;
        if (m.equals("abril") || m.equals("april")) return java.time.Month.APRIL;
        if (m.equals("mayo") || m.equals("may")) return java.time.Month.MAY;
        if (m.equals("junio") || m.equals("june")) return java.time.Month.JUNE;
        if (m.equals("julio") || m.equals("july")) return java.time.Month.JULY;
        if (m.equals("agosto") || m.equals("august")) return java.time.Month.AUGUST;
        if (m.equals("septiembre") || m.equals("september")) return java.time.Month.SEPTEMBER;
        if (m.equals("octubre") || m.equals("october")) return java.time.Month.OCTOBER;
        if (m.equals("noviembre") || m.equals("november")) return java.time.Month.NOVEMBER;
        if (m.equals("diciembre") || m.equals("december")) return java.time.Month.DECEMBER;
        throw new IllegalArgumentException("Mes invalido: " + month);
    }

    private String getSpanishMonth(java.time.Month month) {
        switch (month) {
            case JANUARY: return "Enero";
            case FEBRUARY: return "Febrero";
            case MARCH: return "Marzo";
            case APRIL: return "Abril";
            case MAY: return "Mayo";
            case JUNE: return "Junio";
            case JULY: return "Julio";
            case AUGUST: return "Agosto";
            case SEPTEMBER: return "Septiembre";
            case OCTOBER: return "Octubre";
            case NOVEMBER: return "Noviembre";
            case DECEMBER: return "Diciembre";
            default: return month.toString();
        }
    }

    private String getStoreNameForList(com.groseries.domain.entity.GroceryList list) {
        try {
            var storeRepo = com.groseries.infrastructure.database.DatabaseConnection.getInstance();
            var rs = storeRepo.createStatement().executeQuery("SELECT name FROM stores WHERE id = " + list.getStoreId());
            if (rs.next()) return rs.getString("name");
        } catch (Exception ignored) {}
        return "";
    }
}