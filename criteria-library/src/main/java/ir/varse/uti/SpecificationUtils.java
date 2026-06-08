package ir.varse.uti;

import ir.varse.search.CompareType;
import ir.varse.search.SpecificationField;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class SpecificationUtils {

    private SpecificationUtils() {
    }

    public static <T> Specification<T> buildSpecification(Object request) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            for (Field field : request.getClass().getDeclaredFields()) {
                field.setAccessible(true);

                Object value;
                try {
                    value = field.get(request);
                } catch (IllegalAccessException e) {
                    continue;
                }

                if (value == null) continue;

                String path;
                CompareType compare;

                if (field.isAnnotationPresent(SpecificationField.class)) {
                    SpecificationField spec = field.getAnnotation(SpecificationField.class);
                    path = spec.path().isEmpty() ? field.getName() : spec.path();
                    compare = spec.compareType();
                } else {
                    path = field.getName();
                    compare = CompareType.EQUAL;
                }

                Path<?> attribute = getPath(root, path);

                //SPECIAL HANDLING FOR LocalDate (DAY BASED COMPARE)
                if (value instanceof LocalDate dateValue) {
                    LocalDateTime start = dateValue.atStartOfDay();
                    LocalDateTime end = start.plusDays(1);

                    predicates.add(cb.between(attribute.as(LocalDateTime.class), start, end));

                    continue;
                }

                predicates.add(toPredicate(cb, attribute, compare, value));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Predicate toPredicate(CriteriaBuilder cb, Path<?> attribute, CompareType compare, Object value) {
        Expression<Comparable> comparable = attribute.as(Comparable.class);
        return switch (compare) {
            case EQUAL -> cb.equal(attribute, value);
            case GREATER_THAN -> cb.greaterThan(comparable, (Comparable) value);
            case GREATER_THAN_EQUAL -> cb.greaterThanOrEqualTo(comparable, (Comparable) value);
            case LESS_THAN -> cb.lessThan(comparable, (Comparable) value);
            case LESS_THAN_EQUAL -> cb.lessThanOrEqualTo(comparable, (Comparable) value);
            case LIKE -> cb.like(attribute.as(String.class), "%" + value + "%");
        };
    }

    private static Path<?> getPath(From<?, ?> root, String path) {
        String[] parts = path.split("\\.");
        From<?, ?> joinRoot = root;
        Path<?> attribute = null;

        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];

            boolean isLast = (i == parts.length - 1);

            if (!isLast) {
                joinRoot = joinRoot.join(part);
            } else {
                attribute = joinRoot.get(part);
            }
        }

        return attribute;
    }
}