package com.example.schedule;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class EVEDataInitTask {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String ESI_BASE_URL = "https://esi.evetech.net/latest";

    // 控制是否执行初始化（执行完后改为 false）
    private static final boolean ENABLE_INIT = true;

    /**
     * 应用启动时执行一次性初始化
     */
    @PostConstruct
    public void init() {
        if (!ENABLE_INIT) {
            log.info("数据初始化已禁用");
            return;
        }

        // 检查是否已初始化
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM inv_types", Long.class);
        if (count != null && count > 1000) {
            log.info("inv_types 表已有 {} 条数据，跳过初始化", count);
            return;
        }

        log.info("开始初始化 EVE 市场物品数据...");
        importAllMarketTypes();
    }

    /**
     * 导入所有市场物品
     */
    public void importAllMarketTypes() {
        try {
            // 1. 获取所有市场分组
            List<Integer> marketGroupIds = fetchAllMarketGroups();
            log.info("发现 {} 个市场分组", marketGroupIds.size());

            // 2. 获取每个分组下的物品
            List<Object[]> batchArgs = new ArrayList<>();
            int total = 0;

            for (Integer groupId : marketGroupIds) {
                List<Long> typeIds = fetchTypesByMarketGroup(groupId);

                for (Long typeId : typeIds) {
                    // 批量插入，每 1000 条执行一次
                    batchArgs.add(new Object[]{typeId, "Item_" + typeId, 0.01f, groupId});

                    if (batchArgs.size() >= 1000) {
                        batchInsert(batchArgs);
                        total += batchArgs.size();
                        log.info("已导入 {} 条数据...", total);
                        batchArgs.clear();

                        // 休眠避免限流
                        Thread.sleep(100);
                    }
                }
            }

            // 插入剩余数据
            if (!batchArgs.isEmpty()) {
                batchInsert(batchArgs);
                total += batchArgs.size();
            }

            log.info("数据初始化完成，共导入 {} 条物品", total);

            // 3. 更新物品详细信息（名称、体积等）
            updateTypeDetails();

        } catch (Exception e) {
            log.error("数据初始化失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取所有市场分组 ID
     */
    private List<Integer> fetchAllMarketGroups() {
        List<Integer> groupIds = new ArrayList<>();

        try {
            String url = ESI_BASE_URL + "/markets/groups/?datasource=tranquility";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                for (JsonNode node : root) {
                    groupIds.add(node.asInt());
                }
            }
        } catch (Exception e) {
            log.error("获取市场分组失败: {}", e.getMessage());
        }

        return groupIds;
    }

    /**
     * 获取指定市场分组下的所有物品 ID
     */
    private List<Long> fetchTypesByMarketGroup(Integer groupId) {
        List<Long> typeIds = new ArrayList<>();

        try {
            String url = ESI_BASE_URL + "/markets/groups/" + groupId + "/?datasource=tranquility";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode types = root.get("types");

                if (types != null && types.isArray()) {
                    for (JsonNode node : types) {
                        typeIds.add(node.asLong());
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取分组 {} 物品失败: {}", groupId, e.getMessage());
        }

        return typeIds;
    }

    /**
     * 批量插入
     */
    private void batchInsert(List<Object[]> batchArgs) {
        String sql = "INSERT INTO inv_types (type_id, type_name, volume, market_group_id) " +
                "VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE type_name = VALUES(type_name)";

        jdbcTemplate.batchUpdate(sql, batchArgs);
    }

    /**
     * 更新物品详细信息（可选，耗时较长）
     */
    private void updateTypeDetails() {
        log.info("开始更新物品详细信息（名称、体积）...");

        // 获取所有需要更新的物品（名称为占位符的）
        List<Long> typeIds = jdbcTemplate.queryForList(
                "SELECT type_id FROM inv_types WHERE type_name LIKE 'Item_%' LIMIT 1000",
                Long.class
        );

        int updated = 0;
        for (Long typeId : typeIds) {
            try {
                String url = ESI_BASE_URL + "/universe/types/" + typeId + "/?datasource=tranquility&language=zh";
                ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    JsonNode root = objectMapper.readTree(response.getBody());
                    String name = root.get("name").asText();
                    float volume = root.has("volume") ? (float) root.get("volume").asDouble() : 0.01f;

                    jdbcTemplate.update(
                            "UPDATE inv_types SET type_name = ?, volume = ? WHERE type_id = ?",
                            name, volume, typeId
                    );

                    updated++;
                    if (updated % 100 == 0) {
                        log.info("已更新 {} 条物品详情...", updated);
                        Thread.sleep(500); // 避免限流
                    }
                }
            } catch (Exception e) {
                log.error("更新物品 {} 详情失败: {}", typeId, e.getMessage());
            }
        }

        log.info("物品详情更新完成，共更新 {} 条", updated);
    }
}