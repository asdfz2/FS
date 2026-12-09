-- 种子账号在仓库中以随机强口令哈希锁死（口令已丢弃，不可登录）；
-- 部署者执行本迁移后，再为管理员与演示用户设置各自的私有口令（哈希只存服务器数据库）。
SET NAMES utf8mb4;
DELETE FROM `token`;
UPDATE `users` SET `password`='$2b$10$1Z.gtuNgbwW1pGUyOxSBPOdSWnJVZ95UYsfUKK2cLi2oBoxGbUHSC' WHERE `username`='admin';
UPDATE `yonghu` SET `mima`='$2b$10$65AfKWApwyes5wUuQuITE.ytjh8NoLootJMEXj484bjVt69GwkLv6' WHERE `yonghuming`='用户1';
UPDATE `yonghu` SET `mima`='$2b$10$5bDLiex0RMuKSrrpGv6JjO9DK2I.ZgEqx11RJV1.jn/eG2qbMMRhW' WHERE `yonghuming`='用户3';
UPDATE `yonghu` SET `mima`='$2b$10$kzhXGI1RzGLJTO8ePmtTqe7VnccrApHpCIVziG4b2uu2RBK0n0rai' WHERE `yonghuming`='用户4';
UPDATE `yonghu` SET `mima`='$2b$10$NGlBxtWc3TKoAW4YhFqxYeG4e0PwhSMves/udvJRRvsbR53QIWJN6' WHERE `yonghuming`='用户5';
UPDATE `yonghu` SET `mima`='$2b$10$eEIjKIoAnxqERkUF5YjQn.YhnPKFxEcCiyFLadsOKYXsXd97HllqK' WHERE `yonghuming`='用户6';
UPDATE `yonghu` SET `mima`='$2b$10$0aFEP8XBY9lqHJicRdejveN.LBK2Y.1Tuaq6Dd9Tq6uKLfhBnTYPK' WHERE `yonghuming`='1';
UPDATE `yonghu` SET `mima`='$2b$10$BINUn178r/gMYptXR9LZ4ui/gNNajsy18MDOkfKnwImR8i/pzVFk6' WHERE `yonghuming`='2';
UPDATE `defaultuser` SET `mima`='$2b$10$AuRHRtBoleotsR9ISdlZAOCKrk7V1xNXq2usOh1mrUqc8H28NMZH2' WHERE `username`='用户名1';
UPDATE `defaultuser` SET `mima`='$2b$10$whKrkYx7nGyJtXhZZzrYI.cTfxkJFNow760bSvaMg3v3XAWxEeOWG' WHERE `username`='用户名2';
UPDATE `defaultuser` SET `mima`='$2b$10$jJCzPRtEmtIvzGyXQ2q9WeUM18EjPcjGQd99kgRTA/WU6oz788/QK' WHERE `username`='用户名3';
UPDATE `defaultuser` SET `mima`='$2b$10$qgaxamC.Nz.bD.FnJqsrdug2mPr97caHmKq.uhBEqLJGDzBvLx9AG' WHERE `username`='用户名4';
UPDATE `defaultuser` SET `mima`='$2b$10$gf5HC0BL3H8RMFq019QMDekuR.rnhtiLc7ZskEwN2W9xexcBQC1Ye' WHERE `username`='用户名5';
UPDATE `defaultuser` SET `mima`='$2b$10$SMQPFFwg9REjRvatLZgFEubTfRnCO8oBd0JyUIjCCKr.USPjYHSbK' WHERE `username`='用户名6';
