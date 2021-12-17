#pragma once

#include "aes256.h"
#include <malloc.h>
#include <string>

class crypt {
public:
	crypt(uint8_t *aeskey, int nsize);
	virtual ~crypt();
	int m(int a, int b);
	std::string encrypt(uint8_t *pdata, size_t nlen);
	std::string decrypt(uint8_t *pHexdata, size_t nlen);

private:
	aes256_context ctx;
};

