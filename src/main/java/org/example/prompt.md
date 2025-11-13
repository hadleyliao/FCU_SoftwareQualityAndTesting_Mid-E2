請幫我建立一個完整的 Java 棒球速記播報系統專案，需要完成以下所有任務：

## 專案結構要求
1. 在 src 目錄下建立以下 Java 檔案：
    - InningSummary.java
    - PlayByPlayAnnouncer.java

2. 在 test 目錄下建立：
    - PlayByPlayAnnouncerTest.java

## 具體需求

### 題目1：修正 ArrayIndexOutOfBoundsException
- 在處理速記事件時，必須防止陣列索引超出範圍
- 使用 try-catch 捕捉 ArrayIndexOutOfBoundsException
- 當 batterIndex 超過球員名單長度時，要重置為 0
- 在程式碼中加入註解標示「題目1」

### 題目2：改用例外處理取代錯誤訊息輸出
- 所有錯誤都要使用 try-catch 處理，不只是印出訊息
- 需要處理的例外類型：
    * IllegalArgumentException（格式錯誤）
    * ArrayIndexOutOfBoundsException（陣列越界）
    * 其他 Exception（未預期錯誤）
- 在程式碼中加入註解標示「題目2」

### 題目3：錯誤時寫入 log 檔案
- 建立 logError() 方法
- 寫入到 error.log 檔案（使用 append 模式）
- 包含：時間戳記、錯誤訊息、例外堆疊資訊
- 使用 FileWriter 和 PrintWriter
- 在程式碼中加入註解標示「題目3」

### 題目4：extractRuns() 的 JUnit 測試
- 建立 extractRuns(String event) 方法，從速記字串中提取得分數
- 建立以下測試案例：
    * testExtractRuns_WithRuns()：測試 "2B 1R" 應回傳 1
    * testExtractRuns_NoRuns()：測試 "K" 應回傳 0
    * testExtractRuns_MultipleRuns()：測試 "HR 4R" 應回傳 4
    * testExtractRuns_InvalidFormat()：測試無效格式應回傳 0
- 使用 JUnit 4 或 JUnit 5
- 在程式碼中加入註解標示「題目4」

### 題目5：提高可測試性 - 重構為 getInningSummary()
- 建立 InningSummary 類別，包含以下屬性：
    * runs（得分）
    * hits（安打數）
    * outs（出局數）
    * leftOnBase（殘壘數）
    * bases（壘包狀態陣列）
    * detailLog（詳細播報內容）
    * 所有屬性的 getter 和 setter

- 建立 getInningSummary(String[] events) 方法：
    * 參數：速記事件陣列
    * 回傳：InningSummary 物件
    * 包含所有比賽邏輯處理

- 建立 show(InningSummary summary) 方法：
    * 參數：InningSummary 物件
    * 功能：顯示播報內容和總結報告

- 建立以下 JUnit 測試案例：
    * testGetInningSummary_NormalFlow()：測試正常流程
    * testGetInningSummary_HomeRun()：測試全壘打情況
    * testGetInningSummary_ThreeUp_ThreeDown()：測試三上三下
    * testGetInningSummary_EmptyArray()：測試空陣列
    * testGetInningSummary_InvalidFormat()：測試錯誤格式處理

- 在程式碼中加入註解標示「題目5」

## 速記規則說明
- K：三振
- BB：四壞球保送
- 1B：一壘安打
- 2B：二壘安打
- 3B：三壘安打
- HR：全壘打
- F[N]：高飛接殺（N 為守備位置）
- [N1]-[N2]：滾地球出局
- [事件] [nR]：該事件帶來 n 分打點（例如 "2B 2R"）

## 固定資料
球員名單（道奇隊）：
1. Shohei Ohtani
2. Mookie Betts
3. Freddie Freeman
4. Will Smith
5. Max Muncy
6. Teo. Hernández
7. Gavin Lux
8. Miguel Rojas
9. Andy Pages

守備位置（藍鳥隊）：
1. Vladimir Guerrero Jr.
2. Bo Bichette
3. Matt Chapman
4. Ernie Clement
5. Isiah Kiner-Falefa
6. Daulton Varsho
7. Kevin Kiermaier
8. George Springer
9. Davis Schneider

## 測試案例（main 方法）
請在 PlayByPlayAnnouncer 的 main 方法中加入以下測試：
```java
String[] events = {"BB", "1B", "K", "2B 2R", "F8", "6-3"};
InningSummary summary = getInningSummary(events);
show(summary);
```

預期結果應該包含：
- 得分 (R)：2
- 安打數 (H)：2
- 出局數 (O)：3
- 殘壘數 (LOB)：2

## 輸出格式範例
播報應包含：
- 標題區塊（MLB 即時播報：道奇 vs 藍鳥）
- 每個打席的詳細描述（打者、出局數、壘上狀態、結果）
- 得分發生時的特別提示
- 本局總結報告（得分、安打、出局、殘壘）

## 重要提醒
1. 所有程式碼必須包含清楚的註解，標示題目編號
2. 確保所有 JUnit 測試都能通過
3. 錯誤處理要完整且寫入 log 檔案
4. 程式碼要有良好的可讀性和可維護性
5. 使用正確的 Java 命名規範

請開始建立這個完整的專案，包含所有檔案和測試。