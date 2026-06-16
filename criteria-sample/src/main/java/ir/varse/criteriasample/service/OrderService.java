package ir.varse.criteriasample.service;

import ir.varse.criteriasample.dto.OrderSearchRequest;
import ir.varse.criteriasample.entity.Order;
import ir.varse.criteriasample.repository.OrderRepository;
import ir.varse.uti.SpecificationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;
    private static final String DEFAULT_SORT_BY = "createdAt";

    private final OrderRepository orderRepository;

    @Transactional(readOnly = true)
    public Page<Order> search(OrderSearchRequest request) {

        Pageable pageable = buildPageable(request);

        Specification<Order> spec = SpecificationUtils.buildSpecification(request);

        return orderRepository.findAll(spec, pageable);
    }

    private Pageable buildPageable(OrderSearchRequest request) {
        int page = request.getPage() != null && request.getPage() >= 0
                ? request.getPage()
                : DEFAULT_PAGE;

        int size = request.getSize() != null && request.getSize() > 0
                ? request.getSize()
                : DEFAULT_SIZE;

        String sortBy = StringUtils.hasText(request.getSortBy())
                ? request.getSortBy()
                : DEFAULT_SORT_BY;

        Sort.Direction direction = "asc".equalsIgnoreCase(request.getSortDirection())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }
}