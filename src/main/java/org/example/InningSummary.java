package org.example;

import java.util.Arrays;

/**
 * 題目5: InningSummary 資料類別，用於儲存一局的統計和詳細播報內容
 */
public class InningSummary {
    private int runs;
    private int hits;
    private int outs;
    private int leftOnBase;
    private boolean[] bases = new boolean[3];
    private String detailLog;

    public InningSummary() {
        this.runs = 0;
        this.hits = 0;
        this.outs = 0;
        this.leftOnBase = 0;
        this.bases = new boolean[]{false, false, false};
        this.detailLog = "";
    }

    // getters and setters
    public int getRuns() {
        return runs;
    }

    public void setRuns(int runs) {
        this.runs = runs;
    }

    public int getHits() {
        return hits;
    }

    public void setHits(int hits) {
        this.hits = hits;
    }

    public int getOuts() {
        return outs;
    }

    public void setOuts(int outs) {
        this.outs = outs;
    }

    public int getLeftOnBase() {
        return leftOnBase;
    }

    public void setLeftOnBase(int leftOnBase) {
        this.leftOnBase = leftOnBase;
    }

    public boolean[] getBases() {
        return bases;
    }

    public void setBases(boolean[] bases) {
        if (bases == null || bases.length != 3) throw new IllegalArgumentException("bases must be length 3");
        this.bases = Arrays.copyOf(bases, 3);
    }

    public String getDetailLog() {
        return detailLog;
    }

    public void setDetailLog(String detailLog) {
        this.detailLog = detailLog;
    }

    @Override
    public String toString() {
        return "InningSummary{" +
                "runs=" + runs +
                ", hits=" + hits +
                ", outs=" + outs +
                ", leftOnBase=" + leftOnBase +
                ", bases=" + Arrays.toString(bases) +
                ", detailLog='" + detailLog + '\'' +
                '}';
    }
}

