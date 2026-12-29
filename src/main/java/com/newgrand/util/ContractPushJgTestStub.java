package com.newgrand.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * TODO(联调临时) 发交工 CGI 前覆盖主数据编码；映射齐后删除本类及所有调用。
 */
@Slf4j
public final class ContractPushJgTestStub {

    private static final String COUNTERPARTY_PARTY_CODE = "3000082235";
    private static final String OUR_SIDE_JIA_PARTY_CODE = "10014979";
    private static final String OPERATOR_CODE = "20040114";
    private static final String OPERATOR_ORG_CODE = "10015086";
    private static final String SEAL_INTERFACE_ORG_CODE = "10015086";

    private ContractPushJgTestStub() {
    }

    /** 主合同 1.3：签约主体 + 经办 + 用印 */
    public static void applyMainContract(JSONObject payload) {
        applyOperatorAndSeal(payload, "主合同推送");
        applyPartyList(payload);
    }

    /** 变更合同 1.6：经办 + 用印（无 partyList） */
    public static void applyChangeContract(JSONObject payload) {
        applyOperatorAndSeal(payload, "变更合同推送");
    }

    static void applyOperatorAndSeal(JSONObject payload, String scene) {
        if (payload == null) {
            return;
        }
        payload.put("operatorCode", OPERATOR_CODE);
        payload.put("operatorOrgCode", OPERATOR_ORG_CODE);
        JSONArray sealPlanList = payload.getJSONArray("sealPlanList");
        if (sealPlanList != null) {
            for (int i = 0; i < sealPlanList.size(); i++) {
                JSONObject seal = sealPlanList.getJSONObject(i);
                if (seal != null) {
                    seal.put("planInterfaceOrgCode", SEAL_INTERFACE_ORG_CODE);
                    seal.put("actualInterfaceOrgCode", SEAL_INTERFACE_ORG_CODE);
                }
            }
        }
        log.warn("[{}] 联调临时：已替换 operatorCode/operatorOrgCode/用印机构编码（映射完成后删除 ContractPushJgTestStub）",
                scene);
    }

    private static void applyPartyList(JSONObject payload) {
        JSONArray partyList = payload.getJSONArray("partyList");
        if (partyList == null) {
            return;
        }
        for (int i = 0; i < partyList.size(); i++) {
            JSONObject party = partyList.getJSONObject(i);
            if (party == null) {
                continue;
            }
            if (Boolean.FALSE.equals(party.getBoolean("ourSideFlag"))) {
                party.put("partyCode", COUNTERPARTY_PARTY_CODE);
            } else if (Boolean.TRUE.equals(party.getBoolean("ourSideFlag"))) {
                String identity = StringUtils.trimToEmpty(party.getString("partyIdentity"));
                if ("jia".equals(identity) || "yi".equals(identity)) {
                    party.put("partyCode", OUR_SIDE_JIA_PARTY_CODE);
                }
            }
        }
    }
}