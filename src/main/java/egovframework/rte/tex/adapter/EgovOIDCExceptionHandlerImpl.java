/*
 Copyright 2026 sbeholder6684@gmail.com

 Licensed under the Apache License, Version 2.0 (the "License");
 you may not use this file except in compliance with the License.
 You may obtain a copy of the License at
    http://www.apache.org/licenses/LICENSE-2.0
 Unless required by applicable law or agreed to in writing,
 software distributed under the License is distributed on an "AS IS" BASIS,
 WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 See the License for the specific language governing permissions and limitations under the License.
 */
package egovframework.rte.tex.adapter;

import io.github.sbeholder32167.oidctemplate.client.adapter.ClientOIDCExceptionAdapter;
import io.github.sbeholder32167.oidctemplate.client.exception.AuthenticationCodeFlowException;
import io.github.sbeholder32167.oidctemplate.core.exception.OIDCException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 *
 * OIDC 인증 도중 예외 발생 시 예외 처리 구현 클래스<br>
 * Example..<br>
 *
 * 2026-12-26 v1.0.1 fixed import errors.
 *
 * @author sbeholder6684
 * @version 1.0.1
 * @since 2026-07-03
 */
//-- XML Bean으로 등록됨
public class EgovOIDCExceptionHandlerImpl implements ClientOIDCExceptionAdapter {
    private static final Logger LOGGER = LoggerFactory.getLogger(EgovOIDCExceptionHandlerImpl.class);

    @Override
    public void handleException(OIDCException oe, HttpServletRequest request, HttpServletResponse response) {
        LOGGER.error("{} -- {}", oe.getCategory().name(), oe.getLocalizedMessage());
        if (oe instanceof AuthenticationCodeFlowException){
            AuthenticationCodeFlowException acfe = (AuthenticationCodeFlowException)oe;
            if (acfe.getStep() == AuthenticationCodeFlowException.Step.IDP_AUTH_REDIRECT ||
                acfe.getStep() == AuthenticationCodeFlowException.Step.CHECK_PARAMETERS ||
                acfe.getStep() == AuthenticationCodeFlowException.Step.CHECK_STATE){
                //-- OIDCFilter에서 인증 Flow 도중 예외 발생.
                try {
                    response.sendRedirect("./mbr/loginView.do?login_error=1&category=" + oe.getCategory().name());
                } catch (IOException ex) {
                    LOGGER.error(ex.getLocalizedMessage());
                }
            }
        }
    }
}
