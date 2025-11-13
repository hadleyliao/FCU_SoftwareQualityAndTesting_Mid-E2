package org.example;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * PlayByPlayAnnouncer
 * Implements the baseball scoring/announcing logic with exception handling and logging.
 *
 * 題目1: 處理 batterIndex 的陣列越界並重置
 * 題目2: 使用例外處理取代錯誤訊息輸出
 * 題目3: 寫入錯誤到 error.log
 * 題目4: 提供 extractRuns() 並可被測試
 * 題目5: getInningSummary() 與 show() 實作
 */
public class PlayByPlayAnnouncer {

    private static final String[] DODGERS_LINEUP = new String[]{
            "Shohei Ohtani",
            "Mookie Betts",
            "Freddie Freeman",
            "Will Smith",
            "Max Muncy",
            "Teo. Hernández",
            "Gavin Lux",
            "Miguel Rojas",
            "Andy Pages"
    };

    private static final String[] BLUEJAYS = new String[]{
            "Vladimir Guerrero Jr.",
            "Bo Bichette",
            "Matt Chapman",
            "Ernie Clement",
            "Isiah Kiner-Falefa",
            "Daulton Varsho",
            "Kevin Kiermaier",
            "George Springer",
            "Davis Schneider"
    };

    // 題目3: logError() 寫入 error.log（append 模式）
    public static void logError(String message, Exception e) {
        try (FileWriter fw = new FileWriter("error.log", true);
             PrintWriter pw = new PrintWriter(fw)) {
            String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            pw.println("[" + time + "] " + message);
            if (e != null) {
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));
                pw.println(sw.toString());
            }
            pw.flush();
        } catch (Exception ex) {
            // If logging fails, print to stderr as fallback
            System.err.println("Failed to write to error.log: " + ex.getMessage());
        }
    }

    // 題目4: extractRuns() 從速記字串中提取分數，例如 "2B 2R" -> 2
    public static int extractRuns(String event) {
        if (event == null) return 0;
        try {
            String[] parts = event.split("\\s+");
            for (String part : parts) {
                part = part.trim().toUpperCase(Locale.ROOT);
                if (part.endsWith("R")) {
                    String num = part.substring(0, part.length() - 1);
                    // 只在前綴完全為數字時解析，否則跳過（避免像 "HR" 造成錯誤）
                    if (num.matches("\\d+")) {
                        try {
                            return Integer.parseInt(num);
                        } catch (NumberFormatException nfe) {
                            // 不太可能到這裡，若發生則繼續尋找下一個 token
                        }
                    } else {
                        // non-numeric prefix (e.g. "H" from "HR") -> skip and continue
                        continue;
                    }
                }
            }
        } catch (Exception e) {
            // 題目2: 所有錯誤使用例外處理
            logError("Error extracting runs from event: " + event, e);
        }
        return 0;
    }

    // 題目5: getInningSummary - 將事件陣列轉成 InningSummary
    public static InningSummary getInningSummary(String[] events) {
        InningSummary summary = new InningSummary();
        StringBuilder detail = new StringBuilder();
        boolean[] bases = new boolean[3]; // first, second, third
        int batterIndex = 0;

        for (int i = 0; events != null && i < events.length; i++) {
            if (summary.getOuts() >= 3) break; // half-inning over
            String event = events[i];
            String batter;
            try {
                // 題目1: 防止 Arrays 越界，需要 try-catch 並在越界時重設 batterIndex
                try {
                    batter = DODGERS_LINEUP[batterIndex];
                } catch (ArrayIndexOutOfBoundsException aioobe) {
                    // 題目1: 當 batterIndex 超過球員名單長度時，要重置為 0
                    batterIndex = 0;
                    batter = DODGERS_LINEUP[batterIndex];
                }

                detail.append(String.format("At bat: %s - Event: %s\n", batter, event));

                // 處理 event
                String normalized = event == null ? "" : event.trim().toUpperCase(Locale.ROOT);

                // 檢查是否有分數註記，例如 "2B 2R"
                int runsFromEvent = extractRuns(normalized);
                boolean hasExplicitRuns = runsFromEvent > 0; // if true, don't double-count runner scoring
                if (hasExplicitRuns) {
                    summary.setRuns(summary.getRuns() + runsFromEvent);
                    detail.append(String.format("=> %d run(s) scored!\n", runsFromEvent));
                }

                if (normalized.startsWith("K")) {
                    summary.setOuts(summary.getOuts() + 1);
                    detail.append("Result: Strikeout (K)\n");
                } else if (normalized.startsWith("BB")) {
                    // Walk: 移動壘包，如果一壘有人，推進
                    if (!bases[0]) {
                        bases[0] = true;
                    } else if (!bases[1]) {
                        bases[1] = true;
                    } else if (!bases[2]) {
                        bases[2] = true;
                    } else {
                        // 需計算保送滿壘造成的推進（簡化為一分）
                        if (!hasExplicitRuns) {
                            summary.setRuns(summary.getRuns() + 1);
                            detail.append("Walk with bases loaded -> 1 run scored\n");
                        }
                    }
                    detail.append("Result: Walk (BB)\n");
                } else if (normalized.startsWith("1B")) {
                    summary.setHits(summary.getHits() + 1);
                    // 推進壘包: 從三壘往前
                    if (bases[2]) {
                        if (!hasExplicitRuns) summary.setRuns(summary.getRuns() + 1);
                        bases[2] = false;
                        detail.append("Scored from 3rd\n");
                    }
                    if (bases[1]) {
                        bases[2] = true;
                        bases[1] = false;
                    }
                    if (bases[0]) {
                        bases[1] = true;
                    }
                    bases[0] = true;
                    detail.append("Result: Single (1B)\n");
                } else if (normalized.startsWith("2B")) {
                    summary.setHits(summary.getHits() + 1);
                    // 二壘安打，所有跑者往前兩壘（簡化處理）
                    if (bases[2]) {
                        if (!hasExplicitRuns) summary.setRuns(summary.getRuns() + 1);
                        bases[2] = false;
                    }
                    if (bases[1]) {
                        if (!hasExplicitRuns) summary.setRuns(summary.getRuns() + 1);
                        bases[1] = false;
                    }
                    if (bases[0]) {
                        bases[2] = true;
                        bases[0] = false;
                    }
                    bases[1] = true;
                    detail.append("Result: Double (2B)\n");
                } else if (normalized.startsWith("3B")) {
                    summary.setHits(summary.getHits() + 1);
                    // 三壘安打，所有跑者回本壘
                    if (bases[2]) {
                        if (!hasExplicitRuns) summary.setRuns(summary.getRuns() + 1);
                        bases[2] = false;
                    }
                    if (bases[1]) {
                        if (!hasExplicitRuns) summary.setRuns(summary.getRuns() + 1);
                        bases[1] = false;
                    }
                    if (bases[0]) {
                        if (!hasExplicitRuns) summary.setRuns(summary.getRuns() + 1);
                        bases[0] = false;
                    }
                    bases[2] = true; // batter on third
                    detail.append("Result: Triple (3B)\n");
                } else if (normalized.startsWith("HR")) {
                    summary.setHits(summary.getHits() + 1);
                    int runners = 0;
                    for (boolean b : bases) if (b) runners++;
                    if (!hasExplicitRuns) {
                        summary.setRuns(summary.getRuns() + 1 + runners);
                    }
                    // clear bases
                    bases[0] = bases[1] = bases[2] = false;
                    detail.append(String.format("Result: Home Run (HR) - %d RBI\n", (hasExplicitRuns ? runsFromEvent : (1 + runners))));
                } else if (normalized.matches("F\\d+")) {
                    // Fly out to position N
                    summary.setOuts(summary.getOuts() + 1);
                    detail.append("Result: Fly out\n");
                } else if (normalized.matches("\\d+-\\d+")) {
                    // Ground out with fielder numbers
                    summary.setOuts(summary.getOuts() + 1);
                    detail.append("Result: Ground out\n");
                } else if (normalized.isEmpty()) {
                    // skip
                } else {
                    // If format includes runs only or other notes we already handled runsFromEvent
                    // If it doesn't match known patterns, throw IllegalArgumentException
                    if (runsFromEvent == 0) {
                        throw new IllegalArgumentException("Unknown event format: " + event);
                    }
                }

            } catch (IllegalArgumentException iae) {
                // 題目2: 處理格式錯誤
                logError("IllegalArgumentException processing event: " + event, iae);
                detail.append("[Error] Invalid event format: " + event + "\n");
            } catch (ArrayIndexOutOfBoundsException aioobe) {
                // 題目1 & 題目2: 捕捉陣列越界
                logError("ArrayIndexOutOfBoundsException processing batterIndex: " + batterIndex, aioobe);
                // 重置 batterIndex
                batterIndex = 0;
            } catch (Exception e) {
                // 題目2: 處理其他未預期錯誤
                logError("Unexpected exception processing event: " + event, e);
                detail.append("[Error] Unexpected error processing event: " + event + "\n");
            } finally {
                batterIndex++;
            }
        }

        int lob = 0;
        for (boolean b : bases) if (b) lob++;
        summary.setBases(bases);
        summary.setLeftOnBase(lob);
        summary.setDetailLog(detail.toString());
        return summary;
    }

    // 題目5: show() 用來顯示 InningSummary 的內容
    public static void show(InningSummary summary) {
        System.out.println("======================");
        System.out.println("MLB 即時播報：道奇 vs 藍鳥");
        System.out.println("======================");
        System.out.println(summary.getDetailLog());
        System.out.println("--- 本局總結 ---");
        System.out.println(String.format("得分 (R)：%d", summary.getRuns()));
        System.out.println(String.format("安打數 (H)：%d", summary.getHits()));
        System.out.println(String.format("出局數 (O)：%d", summary.getOuts()));
        System.out.println(String.format("殘壘數 (LOB)：%d", summary.getLeftOnBase()));
    }

    public static void main(String[] args) {
        String[] events = {"BB", "1B", "K", "2B 2R", "F8", "6-3"};
        InningSummary summary = getInningSummary(events);
        show(summary);
    }
}
