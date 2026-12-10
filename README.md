# Bomberman JavaFX

## Open in IntelliJ IDEA
1. Extract this ZIP.
2. Open the `Bomberman-main` folder (the folder containing `pom.xml`).
3. If IntelliJ asks to load/import Maven, choose **Load Maven Project**.
4. Set Project SDK to **JDK 27** in `File > Project Structure > Project`.
5. In `Settings > Build Tools > Maven > Importing`, set JDK for importer to JDK 27 (or Project JDK).
6. Reload Maven using the Maven tool window's **Reload All Maven Projects** button.
7. Open `src/BombermanApp.java` and click the green Run icon next to `main()`.

The project uses Java 17 language/source level for compatibility. JDK 27 is the runtime/compiler JDK; JavaFX 21.0.5 is downloaded by Maven.

## Alternative
Run Maven goal `javafx:run` from IntelliJ's Maven tool window.


## Refactor theo hướng đơn giản

- `BombermanApp`: màn hình menu, hướng dẫn, cài đặt và khởi chạy game.
- `GameController`: nhận phím, điều khiển vòng cập nhật, pause và màn hình kết thúc.
- `GameView`: chỉ vẽ bản đồ, nhân vật, quái, bom, lửa, vật phẩm và HUD.
- `core/GameManager`: quản lý trạng thái ván chơi và phối hợp luật gameplay.
- `entities`: các đối tượng trong game; `Flame` đã được tách khỏi `GameManager`.
- `items/Pickup`: vật phẩm nhặt được đã được tách khỏi `GameManager`.
- `world`: bản đồ, ô đất và đọc dữ liệu map.
- `pathfinding`: tìm đường cho quái.
- `utils`: xử lý input, âm thanh và điểm cao.

Refactor tập trung vào các kiến thức OOP trong bài giảng: lớp/đối tượng, đóng gói, kế thừa, đa hình, enum, mảng và `ArrayList`, vòng lặp, xử lý ngoại lệ và đọc/ghi tệp. Đã bỏ các class không được sử dụng trong luồng game để giảm số file dư thừa. Không bỏ gameplay: các màn chơi, quái thường/quái đuổi/FlameCaster, boss 3 phase, bom dây chuyền, lửa, vật phẩm, mạng, điểm, pause, âm thanh, high score và menu vẫn được giữ.

Lưu ý: JavaFX vẫn được giữ vì đây là thư viện giao diện/đồ họa/âm thanh của game; các event handler JavaFX cần dùng callback để nhận thao tác người chơi.
