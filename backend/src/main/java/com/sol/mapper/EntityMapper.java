package com.sol.mapper;

public interface EntityMapper<E, R> {

    R toResponse(E entity);
}
