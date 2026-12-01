package com.homecon.core.cloud.contract

import com.homecon.core.model.PortfolioPosition

interface SisRemoteDataSource {
    suspend fun pushPortfolioPositions(items: List<PortfolioPosition>): CloudResult<List<String>>
    suspend fun pullPortfolioPositions(sinceEpochMillis: Long): CloudResult<List<PortfolioPosition>>
}
