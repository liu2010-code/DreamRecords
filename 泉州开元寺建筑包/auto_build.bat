@echo off
REM 泉州开元寺 - Windows一键建造脚本
REM 使用方法: 双击运行此文件

title 泉州开元寺自动建造
color 0A

echo ======================================
echo   泉州开元寺自动建造脚本
echo   版本: 1.0
echo   预计用时: 2-3小时
echo ======================================
echo.

echo [提示] 本脚本将显示所有WorldEdit命令
echo [提示] 请在Minecraft游戏内复制执行这些命令
echo.
pause

echo.
echo ====================================
echo  第1阶段: 天王殿 (15分钟)
echo ====================================
type worldedit_scripts\04_天王殿.txt
echo.
pause

echo.
echo ====================================
echo  第2阶段: 大雄宝殿 (25分钟)
echo ====================================
type worldedit_scripts\01_大雄宝殿主体.txt
echo.
pause

echo.
echo ====================================
echo  第3阶段: 东塔 (15分钟)
echo ====================================
type worldedit_scripts\02_东塔_镇国塔.txt
echo.
pause

echo.
echo ====================================
echo  第4阶段: 西塔 (15分钟)
echo ====================================
type worldedit_scripts\03_西塔_仁寿塔.txt
echo.
pause

echo.
echo ====================================
echo  第5阶段: 回廊系统 (15分钟)
echo ====================================
type worldedit_scripts\05_回廊系统.txt
echo.
pause

echo.
echo ====================================
echo  第6阶段: 庭院绿化 (10分钟)
echo ====================================
type worldedit_scripts\06_庭院绿化.txt
echo.
pause

echo.
echo ====================================
echo  第7阶段: 外围结构 (10分钟)
echo ====================================
type worldedit_scripts\07_外围结构.txt
echo.
pause

echo.
echo ====================================
echo  第8阶段: 装饰细节 (15分钟)
echo ====================================
type worldedit_scripts\08_斗拱装饰系统.txt
echo.
pause

echo.
echo ======================================
echo   建造完成!
echo ======================================
echo.
echo 建议操作:
echo   1. 使用 //schem save 泉州开元寺 保存原理图
echo   2. 截图保存作品
echo   3. 添加内部装饰
echo   4. 制作存档备份
echo.
echo 感谢使用! 🏯
echo.
pause
