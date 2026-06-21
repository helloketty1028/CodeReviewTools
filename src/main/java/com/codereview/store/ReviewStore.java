package com.codereview.store;

import com.codereview.model.ReviewTask;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class ReviewStore {

    private final ConcurrentHashMap<String, ReviewTask> store = new ConcurrentHashMap<>();

    public void put(ReviewTask task) {
        store.put(task.getReviewId(), task);
    }

    public ReviewTask get(String reviewId) {
        return store.get(reviewId);
    }
}
