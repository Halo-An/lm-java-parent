package com.zxf.lm.user.filter;

import com.zxf.lm.core.constant.Constants;
import com.zxf.lm.core.utils.StringUtils;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.slf4j.MDC;

/**
 * dubbo filter 支持traceId透传
 *
 * @Author: leiming
 * @CreateTime: 2024-07-24  11:47
 */

@Activate(group = {CommonConstants.PROVIDER, CommonConstants.CONSUMER})
public class ProviderMdcFilter implements Filter {

    @Override
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        RpcContext context = RpcContext.getContext();
        if (context.isConsumerSide()) {
            String traceId = MDC.get(Constants.TRACE_ID);
            if (StringUtils.isNotBlank(traceId)) {
                context.setAttachment(Constants.TRACE_ID, traceId);
            }
        } else if (context.isProviderSide()) {
            String traceId = context.getAttachment(Constants.TRACE_ID);
            if (StringUtils.isNotBlank(traceId)) {
                MDC.put(Constants.TRACE_ID, traceId);
            }
        }
        try {
            return invoker.invoke(invocation);
        } finally {
            MDC.clear();
        }
    }
}
