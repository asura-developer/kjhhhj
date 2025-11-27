package com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.service;

import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model.BranchCurrency;
import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.repository.BranchCurrencyDao;
import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.repository.BranchCurrencyRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BranchCurrencyServiceImpl implements BranchCurrencyService {

    private final BranchCurrencyRepository branchCurrencyRepository;

    private final BranchCurrencyDao branchCurrencyDao;

    @Override
    @Transactional
    public UUID save(BranchCurrency branchCurrency) {

        return branchCurrencyRepository.save(branchCurrency).getBranchCurrencyId();
    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<BranchCurrency> branchCurrencies, List<UUID> deletedBranchCurrencyIds) {

        // DELETE RECORD
        if (deletedBranchCurrencyIds != null && !deletedBranchCurrencyIds.isEmpty()) {
            branchCurrencyRepository.deleteByBranchCurrencyIds(deletedBranchCurrencyIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!branchCurrencies.isEmpty()){

            for (BranchCurrency branchCurrency : branchCurrencies){

                BranchCurrency data = null;

                if (branchCurrency.getBranchCurrencyId() == null){

                    data = new BranchCurrency();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);

                }
                else {

                    data = branchCurrencyRepository.findByBranchCurrencyId(branchCurrency.getBranchCurrencyId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new BranchCurrency();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                data.setBranch(branchCurrency.getBranch());
                data.setPrimaryStatus(branchCurrency.getPrimaryStatus() != null ? branchCurrency.getPrimaryStatus() : 0);
                data.setCurrency(branchCurrency.getCurrency());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                branchCurrencyRepository.save(data);
            }
        }
    }

    @Override
    public Map<String, Object> getSelectionList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? branchCurrencyDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> branchCurrency = branchCurrencyDao.getSelectionList(headers, filter, fields, sorting);

        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : branchCurrency.size()), branchCurrency);
    }
}
