package io.github.OOprojektG10.view;

import java.util.ArrayList;

public class ViewFloats {


    ArrayList<float[]> positions = new ArrayList<>();
    ArrayList<float[]> playerPositions = new ArrayList<>();
    public final static float screenWidth = 320f;
    public final static float screenHeight = 180f;


    //RiverFloats
    public final static float riverPosX = 100f;
    public final static float riverPosY = 77f;
    public final static float cardHeight = 28f;



    public ViewFloats(){
        positions.add(new float[]{125f, 15f});
        positions.add(new float[]{-10f, 85f});
        positions.add(new float[]{15f, 125f});
        positions.add(new float[]{85f, 130f});
        positions.add(new float[]{165f, 130f});
        positions.add(new float[]{230f, 125f});
        positions.add(new float[]{250f, 85f});
    }






}
