-- 轮换演示种子口令：每个账号独立口令与独立盐，执行后请立即在后台改密。
-- 本文件与 FS.sql 的新种子保持一致；口令明文见 README「演示账号」表。
-- 必须先设字符集：中文用户名在默认连接字符集下匹配不上会静默更新 0 行
SET NAMES utf8mb4;
DELETE FROM `token`;
UPDATE `users` SET `password`='$2b$10$2Aen78pKqFIYBMWc10.cDe8SCNek9qTJOOwW8b5k1De.kWj2dxpRO' WHERE `username`='admin';
UPDATE `yonghu` SET `mima`='$2b$10$fb5hcXZfUnqly.Rbo8KCROQLGOtV8CJbeiOSRk/6M1aBBjr9ebgma' WHERE `yonghuming`='用户1';
UPDATE `yonghu` SET `mima`='$2b$10$PML32xuqDxU5CKGIREACOupSDNhnyYIiBFyP3UKkc2lHcxYlFRK2q' WHERE `yonghuming`='用户3';
UPDATE `yonghu` SET `mima`='$2b$10$pwlbv//QV1pxeR.OWn7oKeRTclv9Xib0c7fJyDLiaqQ9Q5vgskLea' WHERE `yonghuming`='用户4';
UPDATE `yonghu` SET `mima`='$2b$10$UBNH32yNqccofXVF7ifVye2VBetbsHDWPEhXmXqqF5qRTkoWoWzO6' WHERE `yonghuming`='用户5';
UPDATE `yonghu` SET `mima`='$2b$10$xPcJR4dWJmQV3M87DrucdulJ3CLmAyH/6oWUZbb/OJUCXqMB1VkwW' WHERE `yonghuming`='用户6';
UPDATE `yonghu` SET `mima`='$2b$10$u4ZF8fppzRoHTtEtCJ0KV.UyOMetxcQS/DvvctdOeMPKBkVBpO9s2' WHERE `yonghuming`='1';
UPDATE `yonghu` SET `mima`='$2b$10$inYrFKnUGAlIM44FHHnN6Omrf8nBAlV6zo2NZhxogA5PoDMB/ANc.' WHERE `yonghuming`='2';
UPDATE `defaultuser` SET `mima`='$2b$10$0m4uta1cCp5C.W9ZxMFDJ.inGiXX2fYFhIh2JuQ.fVsIMQfJ/FdG.' WHERE `username`='用户名1';
UPDATE `defaultuser` SET `mima`='$2b$10$TCXzzAFKGPEiQ/5UkElHcehXYTN6bjQ9aMp5XwQQDbvl7IpKMu3WK' WHERE `username`='用户名2';
UPDATE `defaultuser` SET `mima`='$2b$10$Aj5etoJgr0z9O89FWtOmou1Mc97pGTKEQ1YjI3KjqlcISK71G7L26' WHERE `username`='用户名3';
UPDATE `defaultuser` SET `mima`='$2b$10$p/BZS7z7kUDwoHJ1pHNFUOLEfusaw5JP4xs3SeBTioV1WZ3L7mk6K' WHERE `username`='用户名4';
UPDATE `defaultuser` SET `mima`='$2b$10$uVoMRGWMRcm/fM88JybjWOJme/lq04K965iqGbyqBoSaiQkFNIGTi' WHERE `username`='用户名5';
UPDATE `defaultuser` SET `mima`='$2b$10$gtY16ktZkMqnHWd4WGyjh./QxMSiSl8OeCXd45PnyoaF8vMV5Id5e' WHERE `username`='用户名6';
