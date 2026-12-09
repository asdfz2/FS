-- 轮换演示种子口令：口令不写入仓库（明文只由维护者保管），执行后立即在后台改密。
-- 必须先设字符集：中文用户名在默认连接字符集下匹配不上会静默更新 0 行。
SET NAMES utf8mb4;
DELETE FROM `token`;
UPDATE `users` SET `password`='$2b$10$uTXzzqB6SQISGU9KxUR0Xue6a1ERNHsFoeeQDXCCIGq11Kp/35Asu' WHERE `username`='admin';
UPDATE `yonghu` SET `mima`='$2b$10$xy07c4A5o4/Ym7ZEtZuBLuUm1naZXArA7ar0Zxsk0fs0m9hzG3YAy' WHERE `yonghuming`='用户1';
UPDATE `yonghu` SET `mima`='$2b$10$PQeRBf7BYufInvyumhn74.S4/clCThOrKHcGmDbawyolyh0DTXdZK' WHERE `yonghuming`='用户3';
UPDATE `yonghu` SET `mima`='$2b$10$iu2Ypqt.qh.zYDmzVnCpW.4O.j7AXIwmwP7isEQCQDFeJrAwhx5eK' WHERE `yonghuming`='用户4';
UPDATE `yonghu` SET `mima`='$2b$10$7RQLzBSLwmn.tbSgNxmSm.Pbkz71Am5rnq6cQ3e/Uj/h2an0y3z5C' WHERE `yonghuming`='用户5';
UPDATE `yonghu` SET `mima`='$2b$10$9oHZTmsMiGQsqpOE61a73O3L4exLNs1SwgSJL8gfkXd/R25fHho3K' WHERE `yonghuming`='用户6';
UPDATE `yonghu` SET `mima`='$2b$10$asWl877.06ibEAKqRjCCuOlolSss/2OBXZ.WVwwUt4M8fhLnDz27e' WHERE `yonghuming`='1';
UPDATE `yonghu` SET `mima`='$2b$10$MtMrT.WcEnLmAV3vOvco7.g6TPG3sqDupfrNi8C8CXpNFiHJpGAT6' WHERE `yonghuming`='2';
UPDATE `defaultuser` SET `mima`='$2b$10$JPAD.jtCYWo.JPQnK.yqE.Rtl2mzSNoJboZVzG5dqtRqhat2IpH0O' WHERE `username`='用户名1';
UPDATE `defaultuser` SET `mima`='$2b$10$ghtpPn7BvkAgRPiE8chXJ.3kYzKLN.KbgGJi65sAziJt7uVmo3F/i' WHERE `username`='用户名2';
UPDATE `defaultuser` SET `mima`='$2b$10$sM3RR.Z5U8PJeNpiwY5vBuU3bJ8heTbo1C1Nqf9y2s8qsIGX95Zy.' WHERE `username`='用户名3';
UPDATE `defaultuser` SET `mima`='$2b$10$xDf63SfsotxiMXy4lnka6.fpEKR7rE2Ou2aOPMP5b/V.Zq91WfJ.O' WHERE `username`='用户名4';
UPDATE `defaultuser` SET `mima`='$2b$10$IPBaWEm8xmslGJwPXPmM0u/rZlJcN0oLmqLPDGQiho9GIpWxxJEiq' WHERE `username`='用户名5';
UPDATE `defaultuser` SET `mima`='$2b$10$iL2BrFk8v05ieiFDwsx8W.jqJIxJVlt0XMVdkA4qChakVMELokPW2' WHERE `username`='用户名6';
