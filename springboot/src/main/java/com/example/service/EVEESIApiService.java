package com.example.service;

import com.example.entity.EVEMarketOrder;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class EVEESIApiService {

    private static final String ESI_BASE_URL = "https://esi.evetech.net/latest";
    private static final int JITA_SYSTEM_ID = 30000142;
    private static final int FORGE_REGION_ID = 10000002;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 从 ESI 获取指定物品在 Jita 的所有市场订单
     */
    public List<EVEMarketOrder> fetchMarketOrdersFromESI(Long typeId) {
        List<EVEMarketOrder> orders = new ArrayList<>();

        try {
            String url = String.format("%s/markets/%d/orders/?datasource=tranquility&order_type=all&type_id=%d&page=1",
                    ESI_BASE_URL, FORGE_REGION_ID, typeId);

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());

                for (JsonNode node : root) {
                    int systemId = node.get("system_id").asInt();
                    if (systemId != JITA_SYSTEM_ID) {
                        continue;
                    }

                    EVEMarketOrder order = new EVEMarketOrder();
                    order.setOrderId(node.get("order_id").asLong());
                    order.setTypeId(typeId);
                    order.setLocationId(node.get("location_id").asLong());
                    order.setSystemId(systemId);
                    order.setPrice(new BigDecimal(node.get("price").asText()));
                    order.setVolumeRemain(node.get("volume_remain").asInt());
                    order.setVolumeTotal(node.get("volume_total").asInt());
                    order.setMinVolume(node.has("min_volume") ? node.get("min_volume").asInt() : 1);

                    boolean isBuyOrder = node.get("is_buy_order").asBoolean();
                    order.setIsBuyOrder(isBuyOrder ? 1 : 0);

                    String issuedStr = node.get("issued").asText();
                    order.setIssued(LocalDateTime.parse(issuedStr, DateTimeFormatter.ISO_DATE_TIME));

                    order.setDuration(node.get("duration").asInt());
                    order.setOrderRange(node.has("range") ? node.get("range").asText() : "station");

                    orders.add(order);
                }
            }
        } catch (Exception e) {
            log.error("获取市场订单失败: {}", e.getMessage());
        }

        return orders;
    }

    /**
     * 从 ESI 获取物品信息
     */
    public String fetchTypeNameFromESI(Long typeId) {
        try {
            String url = String.format("%s/universe/types/%d/?datasource=tranquility&language=zh",
                    ESI_BASE_URL, typeId);

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                return root.get("name").asText();
            }
        } catch (Exception e) {
            log.error("获取物品信息失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 通过名称搜索物品 ID（使用 ESI 搜索端点）- 只保留这一个
     */
    public List<Long> searchTypeIdsByName(String name) {
        List<Long> typeIds = new ArrayList<>();

        try {
            String encodedName = URLEncoder.encode(name, StandardCharsets.UTF_8);
            String url = String.format("%s/search/?categories=inventory_type&datasource=tranquility&language=zh&search=%s&strict=false",
                    ESI_BASE_URL, encodedName);

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode inventoryType = root.get("inventory_type");

                if (inventoryType != null && inventoryType.isArray()) {
                    for (JsonNode node : inventoryType) {
                        typeIds.add(node.asLong());
                    }
                }
            }
        } catch (Exception e) {
            log.error("ESI 搜索失败: {}", e.getMessage());
        }

        return typeIds;
    }
}