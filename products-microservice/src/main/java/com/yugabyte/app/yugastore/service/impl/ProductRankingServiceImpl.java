package com.yugabyte.app.yugastore.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yugabyte.app.yugastore.domain.ProductRanking;
import com.yugabyte.app.yugastore.repo.ProductRankingRepository;
import com.yugabyte.app.yugastore.service.ProductRankingService;

@Service
public class ProductRankingServiceImpl implements ProductRankingService {
	
	private final ProductRankingRepository productRankingRepository;
	
	@Autowired
	public ProductRankingServiceImpl(ProductRankingRepository productRankingRepository) {
		this.productRankingRepository = productRankingRepository;
	}

	@Override
	public Optional<ProductRanking> findProductRankingById(String asin) {
		
		return productRankingRepository.findProductRankingById(asin);
	}

	@Override
	public List<ProductRanking> getProductsByCategory(String category, int limit, int offset) {
		return productRankingRepository.getProductsByCategory(category, limit, offset);
	}

	@Override
	public List<ProductRanking> getProductsByCategory(String category, int limit, int offset, Double minPrice, Double maxPrice) {
		List<ProductRanking> all = productRankingRepository.getAllProductsByCategory(category);
		List<ProductRanking> filtered = all.stream()
			.filter(p -> p.getPrice() != null)
			.filter(p -> (minPrice == null || p.getPrice() >= minPrice))
			.filter(p -> (maxPrice == null || p.getPrice() <= maxPrice))
			.collect(Collectors.toList());
		int fromIndex = Math.min(offset, filtered.size());
		int toIndex = Math.min(offset + limit, filtered.size());
		return filtered.subList(fromIndex, toIndex);
	}

}
