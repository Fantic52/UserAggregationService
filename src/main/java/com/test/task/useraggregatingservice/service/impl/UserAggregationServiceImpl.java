package com.test.task.useraggregatingservice.service.impl;

import com.test.task.useraggregatingservice.configuration.db.DataSourcesProperties;
import com.test.task.useraggregatingservice.dto.response.PageResponse;
import com.test.task.useraggregatingservice.dto.response.UserResponse;
import com.test.task.useraggregatingservice.mapper.UserMapper;
import com.test.task.useraggregatingservice.model.UserModel;
import com.test.task.useraggregatingservice.service.UserAggregationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserAggregationServiceImpl implements UserAggregationService {

    private final UserMapper userMapper;
    private final DataSourcesProperties dataSourcesProperties;

    @Override
    public PageResponse<UserResponse> getAllUsers(int page, int size, String name, String surname, String username) {
        log.info("Starting get users --- page={}, size={}, username={}, name={}, surname={}", page, size, username, name, surname);

        var resultUsers = new ArrayList<UserModel>();
        int offset = page * size;
        int remaining = size;
        int total = 0;
        int skipped = 0;

        for (var dsConfig : dataSourcesProperties.getDataSources()) {
            log.info("Processing datasource --- db={}", dsConfig.getName());

            try (var connection = DriverManager.getConnection(dsConfig.getUrl(), dsConfig.getUser(), dsConfig.getPassword())) {
                var queryData = buildQuery(dsConfig, name, surname, username);
                int matchedCount = countMatchingRecords(connection, dsConfig, queryData);

                total += matchedCount;
                log.info("Count query result --- db={}, matched={}, total={}", dsConfig.getName(), matchedCount, total);

                if (skipped + matchedCount <= offset) {
                    skipped += matchedCount;
                    log.info("Skipping datasource --- db={}, skippedCount={}, skippedTotal={}", dsConfig.getName(), matchedCount, skipped);
                    continue;
                }

                int localOffset = Math.max(0, offset - skipped);
                var fetched = fetchUsers(connection, dsConfig, queryData, localOffset, remaining);
                resultUsers.addAll(fetched.users());
                remaining -= fetched.count();
                skipped += matchedCount;
            } catch (SQLException e) {
                log.error("Error reading data --- db={}, message={}", dsConfig.getName(), e.getMessage(), e);
                throw new RuntimeException("Error reading data from " + dsConfig.getName(), e);
            }
        }

        log.info("Finished get users --- totalUsers={}, page={}, size={}", total, page, size);
        return new PageResponse<>(userMapper.toDto(resultUsers), page, size, total);
    }

    private record QueryData(StringBuilder baseQuery, List<Object> params) {
    }

    private QueryData buildQuery(DataSourcesProperties.DataSourceConfig dbConfig, String name, String surname, String username) {
        var mappingUserFields = dbConfig.getMapping();
        var baseQuery = new StringBuilder(" FROM " + dbConfig.getTable() + " WHERE 1=1");
        var params = new ArrayList<>();

        if (name != null && !name.isBlank()) {
            baseQuery.append(" AND LOWER(").append(mappingUserFields.getName()).append(") LIKE LOWER(?)");
            params.add("%" + name + "%");
        }
        if (surname != null && !surname.isBlank()) {
            baseQuery.append(" AND LOWER(").append(mappingUserFields.getSurname()).append(") LIKE LOWER(?)");
            params.add("%" + surname + "%");
        }
        if (username != null && !username.isBlank()) {
            baseQuery.append(" AND LOWER(").append(mappingUserFields.getUsername()).append(") LIKE LOWER(?)");
            params.add("%" + username + "%");
        }

        return new QueryData(baseQuery, params);
    }

    private int countMatchingRecords(Connection connection, DataSourcesProperties.DataSourceConfig dsConfig, QueryData queryData) throws SQLException {
        var countSql = "SELECT COUNT(*) " + queryData.baseQuery();
        try (var stmt = connection.prepareStatement(countSql)) {
            setQueryParams(stmt, queryData.params());
            try (var rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private record FetchResult(List<UserModel> users, int count) {
    }

    private FetchResult fetchUsers(Connection connection, DataSourcesProperties.DataSourceConfig dsConfig, QueryData queryData, int offset, int limit) throws SQLException {
        var mapping = dsConfig.getMapping();
        var selectSql = "SELECT * " + queryData.baseQuery() +
                " ORDER BY " + mapping.getUsername() + " ASC LIMIT ? OFFSET ?";

        try (var stmt = connection.prepareStatement(selectSql)) {
            var extendedParams = new ArrayList<>(queryData.params());
            extendedParams.add(limit);
            extendedParams.add(offset);
            setQueryParams(stmt, extendedParams);

            var users = new ArrayList<UserModel>();
            try (var rs = stmt.executeQuery()) {
                int count = 0;
                while (rs.next() && count < limit) {
                    var user = new UserModel();
                    user.setId(rs.getString(mapping.getId()));
                    user.setUsername(rs.getString(mapping.getUsername()));
                    user.setName(rs.getString(mapping.getName()));
                    user.setSurname(rs.getString(mapping.getSurname()));
                    users.add(user);
                    count++;
                }
                return new FetchResult(users, count);
            }
        }
    }

    private void setQueryParams(PreparedStatement stmt, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object param = params.get(i);
            int index = i + 1;

            if (param instanceof Integer) {
                stmt.setInt(index, (Integer) param);
            } else if (param instanceof Long) {
                stmt.setLong(index, (Long) param);
            } else if (param instanceof Boolean) {
                stmt.setBoolean(index, (Boolean) param);
            } else if (param instanceof Double) {
                stmt.setDouble(index, (Double) param);
            } else if (param instanceof Float) {
                stmt.setFloat(index, (Float) param);
            } else if (param == null) {
                stmt.setObject(index, null);
            } else {
                stmt.setString(index, param.toString());
            }
        }
    }
}