package ir.varse.uti;

import ir.varse.search.CompareType;
import ir.varse.search.SpecificationField;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class SpecificationUtils {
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

                if (value instanceof LocalDate dateValue) {
                    LocalDateTime start = dateValue.atStartOfDay();
                    LocalDateTime end = start.plusDays(1);

                    predicates.add(
                            cb.between(attribute.as(LocalDateTime.class), start, end)
                    );

                    continue;
                }

                switch (compare) {
                    case EQUAL:
                        predicates.add(cb.equal(attribute, value));
                        break;

                    case GREATER_THAN:
                        predicates.add(cb.greaterThan(attribute.as(Comparable.class), (Comparable) value));
                        break;

                    case GREATER_THAN_EQUAL:
                        predicates.add(cb.greaterThanOrEqualTo(attribute.as(Comparable.class), (Comparable) value));
                        break;

                    case LESS_THAN:
                        predicates.add(cb.lessThan(attribute.as(Comparable.class), (Comparable) value));
                        break;

                    case LESS_THAN_EQUAL:
                        predicates.add(cb.lessThanOrEqualTo(attribute.as(Comparable.class), (Comparable) value));
                        break;

                    case LIKE:
                        predicates.add(cb.like(attribute.as(String.class), "%" + value + "%"));
                        break;
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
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