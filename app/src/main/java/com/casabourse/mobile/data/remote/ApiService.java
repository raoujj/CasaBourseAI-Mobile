/*
 * Fichier : ApiService.java
 * Responsable : ALI RAOUJ
 * Rôle : Interface de contrat REST déclarant les endpoints d'ASP.NET Core Web API
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.data.remote;

import com.casabourse.mobile.data.remote.dto.DividendDto;
import com.casabourse.mobile.data.remote.dto.InstrumentDto;
import com.casabourse.mobile.data.remote.dto.NewsDto;
import com.casabourse.mobile.data.remote.dto.OverviewDto;
import com.casabourse.mobile.data.remote.dto.PortfolioDto;
import com.casabourse.mobile.data.remote.dto.PredictionDto;
import com.casabourse.mobile.data.remote.dto.PredictionEvaluationDto;
import com.casabourse.mobile.data.remote.dto.PriceHistoryDto;
import com.casabourse.mobile.data.remote.dto.StatisticsDto;
import com.casabourse.mobile.data.remote.dto.TradeOrderDto;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @GET("api/v1/health")
    Call<ResponseBody> checkHealth();

    @GET("api/v1/instruments")
    Call<List<InstrumentDto>> getInstruments();

    @GET("api/v1/instruments/{id}/overview")
    Call<OverviewDto> getInstrumentOverview(@Path("id") String id);

    @GET("api/v1/instruments/{id}/prices")
    Call<List<PriceHistoryDto>> getPriceHistory(
            @Path("id") String id,
            @Query("frequency") String frequency
    );

    @GET("api/v1/instruments/{id}/statistics")
    Call<StatisticsDto> getInstrumentStatistics(
            @Path("id") String id,
            @Query("frequency") String frequency
    );

    @GET("api/v1/instruments/{id}/predictions/latest")
    Call<PredictionDto> getLatestPrediction(
            @Path("id") String id,
            @Query("frequency") String frequency
    );

    @GET("api/v1/instruments/{id}/predictions/evaluations")
    Call<List<PredictionEvaluationDto>> getPredictionEvaluations(
            @Path("id") String id,
            @Query("frequency") String frequency
    );

    @GET("api/v1/news")
    Call<List<NewsDto>> getNews();

    @GET("api/v1/news/{id}")
    Call<NewsDto> getNewsById(@Path("id") String id);

    @GET("api/v1/dividends")
    Call<List<DividendDto>> getDividends(@Query("year") Integer year);

    @GET("api/v1/favorites")
    Call<List<InstrumentDto>> getFavorites();

    @POST("api/v1/favorites/{instrumentId}")
    Call<ResponseBody> addFavorite(@Path("instrumentId") String instrumentId);

    @DELETE("api/v1/favorites/{instrumentId}")
    Call<ResponseBody> removeFavorite(@Path("instrumentId") String instrumentId);

    @GET("api/v1/portfolio")
    Call<PortfolioDto> getPortfolio();

    @GET("api/v1/trade-orders")
    Call<List<TradeOrderDto>> getTradeOrders();

    @POST("api/v1/trade-orders")
    Call<TradeOrderDto> createTradeOrder(
            @Header("Idempotency-Key") String idempotencyKey,
            @Body TradeOrderDto orderRequest
    );
}