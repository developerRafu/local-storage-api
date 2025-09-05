package com.rafu.local_cloud_storage.util;
import com.rafu.local_cloud_storage.vo.request.GetFileRequest;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.lang.reflect.Field;
import java.util.Arrays;

public class ReflectionFilterUtil {

    public static <T> Example<T> buildExampleFromFilters(T probe, Object filterRequest) {
        Field[] fields = filterRequest.getClass().getDeclaredFields();

        for (Field field : fields) {
            field.setAccessible(true);

            try {
                Object value = field.get(filterRequest);
                String fieldName = field.getName();

                if (isPaginationOrSortField(fieldName)) {
                    continue;
                }

                if (value != null && !value.toString().trim().isEmpty()) {
                    Field probeField = probe.getClass().getDeclaredField(fieldName);
                    probeField.setAccessible(true);
                    probeField.set(probe, value);
                }

            } catch (IllegalAccessException | NoSuchFieldException e) {
                throw new RuntimeException("Erro ao acessar campo via reflection", e);
            }
        }

        ExampleMatcher matcher = ExampleMatcher.matching()
                .withIgnoreNullValues()
                .withIgnoreCase()
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);

        return Example.of(probe, matcher);
    }

    private static boolean isPaginationOrSortField(String fieldName) {
        return Arrays.asList("page", "pageSize", "orderBy", "orderField").contains(fieldName);
    }

    public static boolean hasFilters(GetFileRequest request) {
        Field[] fields = request.getClass().getDeclaredFields();

        for (Field field : fields) {
            field.setAccessible(true);

            try {
                Object value = field.get(request);
                String fieldName = field.getName();

                if (!isPaginationOrSortField(fieldName) &&
                        value != null && !value.toString().trim().isEmpty()) {
                    return true;
                }

            } catch (IllegalAccessException e) {
                throw new RuntimeException("Erro ao verificar filtros", e);
            }
        }

        return false;
    }
}