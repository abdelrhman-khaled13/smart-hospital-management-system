package service;

import common.Result;

public interface QueueService {
    Result closeToken(String tokenId);
}
