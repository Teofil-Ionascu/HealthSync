package com.example.healthapp;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class SharedViewModel extends ViewModel {
    private MutableLiveData<Integer> stepCount = new MutableLiveData<>();
    private MutableLiveData<Float> caloriesBurned = new MutableLiveData<>();
    private final MutableLiveData<Long> sleepDuration = new MutableLiveData<>();

    public SharedViewModel() {}

    public LiveData<Integer> getStepCount() {
        return stepCount;
    }

    public void setStepCount(int steps) {
        stepCount.setValue(steps);
    }

    public LiveData<Float> getCaloriesBurned() {
        return caloriesBurned;
    }

    public void setCaloriesBurned(float calories) {
        caloriesBurned.setValue(calories);
    }

    public LiveData<Long> getSleepDuration() {
        return sleepDuration;
    }

    public void setSleepDurationMillis(long millis) {
        sleepDuration.setValue(millis);
    }
}
