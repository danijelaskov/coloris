/*
 * Copyright (C) 2019  Danijel Askov
 *
 * This file is part of Coloris.
 *
 * Coloris is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Coloris is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package askov.schoolprojects.cg.coloris.sprites;

import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.scene.Group;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.util.Duration;
/**
 *
 * @author Danijel Askov
 */
public class Well extends Frame {

    private static final Color BACKGROUND_COLOR = Color.web("0x0000DD", 0.5);
    private static final int NUM_SEGMENTS = 55;

    private static final double RELATIVE_WELL_HEIGHT = 1.4;

    private final SquareMatrix squareMatrix;
    private final Block fallingBlock;
    private final Group limitLine;
    private final double matrixSquareHeight;
    private final double markerSegmentHeight;
    private final int baseMarkerIndex;
    private int currentMarkerIndex;
    private int displayedOverflowRows = Block.DEFAULT_NUM_SQUARES;

    public Well(double squareMatrixWidth, double squareMatrixHeight) {
        super(squareMatrixWidth, RELATIVE_WELL_HEIGHT * squareMatrixHeight, NUM_SEGMENTS, BACKGROUND_COLOR);

        int markerIndex = (int)((((RELATIVE_WELL_HEIGHT - 1) * squareMatrixHeight + (2.0 / 3.0) * Block.DEFAULT_NUM_SQUARES * (squareMatrixHeight / SquareMatrix.DEFAULT_NUM_ROWS)) / (RELATIVE_WELL_HEIGHT * squareMatrixHeight)) * NUM_SEGMENTS);
        segmentsLeft[markerIndex].setFillType(FillType.YELLOW);
        segmentsRight[markerIndex].setFillType(FillType.YELLOW_INVERTED);
        baseMarkerIndex = markerIndex;
        currentMarkerIndex = markerIndex;

        squareMatrix = new SquareMatrix(squareMatrixWidth, squareMatrixHeight);
        matrixSquareHeight = squareMatrixHeight / squareMatrix.getNumRows();
        fallingBlock = new Block(squareMatrixWidth / squareMatrix.getNumColumns(), squareMatrixWidth / squareMatrix.getNumColumns());

        squareMatrix.setTranslateX(super.getBorderSize());
        squareMatrix.setTranslateY(super.getBorderSize() + (RELATIVE_WELL_HEIGHT - 1) * squareMatrixHeight);

        // Linha neon do limite dos blocos
        double markerSegmentHeight = (RELATIVE_WELL_HEIGHT * squareMatrixHeight) / NUM_SEGMENTS;
        this.markerSegmentHeight = markerSegmentHeight;
        double limitY = super.getBorderSize() + markerIndex * markerSegmentHeight + markerSegmentHeight / 2;
        double lineStartX = super.getBorderSize();
        double lineEndX = super.getBorderSize() + squareMatrixWidth;

        // Brilho: linha larga, translúcida e borrada
        Line glow = new Line(lineStartX, limitY, lineEndX, limitY);
        glow.setStroke(Color.web("0xFFEE00", 0.6));
        glow.setStrokeWidth(7);
        glow.setEffect(new GaussianBlur(8));

        // Núcleo: fio fino e claro, com halo
        Line core = new Line(lineStartX, limitY, lineEndX, limitY);
        core.setStroke(Color.web("0xFFFFCC"));
        core.setStrokeWidth(1.5);
        core.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.web("0xFFEE00"), 10, 0.6, 0, 0));

        limitLine = new Group(glow, core);
        limitLine.setMouseTransparent(true);

        // Pulsação leve, como um fio de energia
        FadeTransition pulse = new FadeTransition(Duration.seconds(0.8), limitLine);
        pulse.setFromValue(1.0);
        pulse.setToValue(0.55);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);
        pulse.play();

        super.getChildren().addAll(squareMatrix, fallingBlock, limitLine);
    }


    public SquareMatrix getSquareMatrix() {
        return squareMatrix;
    }

    public Block getFallingBlock() {
        return fallingBlock;
    }

    @Override
    public void update() {
        squareMatrix.update();
        updateLimitLine();
    }

    /** Move a linha neon e as marcas amarelas laterais para acompanhar o limite de fim de jogo do nível atual. */
    private void updateLimitLine() {
        int overflowRows = squareMatrix.getOverflowRows();
        if (overflowRows == displayedOverflowRows) {
            return;
        }
        displayedOverflowRows = overflowRows;

        // A posição original corresponde a Block.DEFAULT_NUM_SQUARES linhas; cada linha a menos sobe a marca
        int shift = (int) Math.round((overflowRows - Block.DEFAULT_NUM_SQUARES) * matrixSquareHeight / markerSegmentHeight);
        int newMarkerIndex = Math.max(0, Math.min(NUM_SEGMENTS - 1, baseMarkerIndex + shift));

        segmentsLeft[currentMarkerIndex].setFillType(FillType.BLUE);
        segmentsRight[currentMarkerIndex].setFillType(FillType.BLUE_INVERTED);
        segmentsLeft[newMarkerIndex].setFillType(FillType.YELLOW);
        segmentsRight[newMarkerIndex].setFillType(FillType.YELLOW_INVERTED);
        currentMarkerIndex = newMarkerIndex;

        limitLine.setTranslateY((newMarkerIndex - baseMarkerIndex) * markerSegmentHeight);
    }

}