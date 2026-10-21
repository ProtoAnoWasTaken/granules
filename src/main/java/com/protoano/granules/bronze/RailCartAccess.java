package com.protoano.granules.bronze;

public interface RailCartAccess {
    double granules$maxRailSpeed(net.minecraft.server.level.ServerLevel level);

    BronzeRailController.State granules$railState();
}
