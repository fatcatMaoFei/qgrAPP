package com.qiuguanru.coursenotes.network;

import com.qiuguanru.coursenotes.model.*;

import java.util.List;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {
    @POST("api/auth/register")
    Call<AuthResponse> register(@Body AuthRequest request);

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body AuthRequest request);

    @GET("api/courses")
    Call<List<Course>> listCourses();

    @POST("api/courses")
    Call<Course> createCourse(@Body CourseCreateRequest request);

    @PUT("api/courses/{courseId}")
    Call<Course> updateCourse(@Path("courseId") long courseId, @Body CourseUpdateRequest request);

    @DELETE("api/courses/{courseId}")
    Call<Void> deleteCourse(@Path("courseId") long courseId);

    @GET("api/courses/{courseId}/notes")
    Call<List<Note>> listNotes(@Path("courseId") long courseId);

    @POST("api/courses/{courseId}/notes")
    Call<Note> createNote(@Path("courseId") long courseId, @Body NoteCreateRequest request);

    @GET("api/notes/{noteId}")
    Call<Note> getNote(@Path("noteId") long noteId);

    @PUT("api/notes/{noteId}")
    Call<Note> updateNote(@Path("noteId") long noteId, @Body NoteUpdateRequest request);

    @DELETE("api/notes/{noteId}")
    Call<Void> deleteNote(@Path("noteId") long noteId);

    @Multipart
    @POST("api/notes/{noteId}/media")
    Call<Media> uploadMedia(@Path("noteId") long noteId, @Part MultipartBody.Part file);

    @DELETE("api/media/{mediaId}")
    Call<Void> deleteMedia(@Path("mediaId") long mediaId);

    @GET("api/search")
    Call<List<SearchResult>> searchGlobal(@Query("q") String q);

    @GET("api/courses/{courseId}/search")
    Call<List<SearchResult>> searchInCourse(@Path("courseId") long courseId, @Query("q") String q);
}

